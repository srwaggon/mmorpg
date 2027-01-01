package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.ability.AbilityCooldownTracker;
import com.github.srwaggon.mmorpg.actor.controller.ActorController;
import com.github.srwaggon.mmorpg.effect.ActiveEffectContainer;
import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.equipment.BlockProfile;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentLoadout;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.equipment.InPlaceEquipmentLoadout;
import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.loot.LootTable;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;
import com.github.srwaggon.mmorpg.simulation.combat.ThreatTable;
import com.github.srwaggon.mmorpg.simulation.movement.MovementStyle;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SizedMovable;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.SpriteAnchor;
import com.github.srwaggon.mmorpg.world.entity.EffectReceiver;
import com.github.srwaggon.mmorpg.world.entity.Identifiable;
import com.github.srwaggon.mmorpg.world.entity.WorldEntity;

import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.Optional;

public class Actor implements Identifiable<String>, WorldEntity, SizedMovable, EffectReceiver {

  public static final float DEFAULT_MELEE_RANGE = 16f;
  private static final float DEFAULT_SIZE = 24f;
  public static final int DEFAULT_INVENTORY_CAPACITY = 20;
  public static final float DEFAULT_MOVE_SPEED = 140f;
  public static final long BLOCK_RECOVERY_MS = 300L;
  public static final float BLOCK_MOVE_SPEED_MULTIPLIER = 0.6f;
  public static final long PARRY_WINDOW_MS = 250L;
  public static final float PARRY_HASTE_REDUCTION_RATIO = 0.40f;
  public static final float PARRY_HASTE_MINIMUM_REMAINING_RATIO = 0.20f;
  public static final float DEFAULT_INTERACTION_REACH = 16f;

  public String id;
  public String name;
  public FactionMembership factions = FactionMembership.empty();
  public ActorController controller;

  public String spawnMapId;
  public float spawnX;
  public float spawnY;
  public long respawnDelayMs = 5000L;
  public long respawnAtMs;

  public String mapId;
  public float x;
  public float y;

  public CardinalDirection facing = CardinalDirection.DOWN;
  public float velocityX;
  public float velocityY;
  public float moveSpeed = DEFAULT_MOVE_SPEED;
  public MovementStyle movementStyle = MovementStyle.WalkingMovement.INSTANCE;
  private String lastWarpTileKey;

  public float width = DEFAULT_SIZE;
  public float height = DEFAULT_SIZE;

  public float interactionReach = DEFAULT_INTERACTION_REACH;
  public @Nullable String openContainerPropId;
  public @Nullable String activeStationPropId;

  public int hitPoints;
  public int hitPointsMaximum;
  public Map<DamageType, Integer> baseDeflections = Map.of();
  public Map<DamageType, Integer> baseResistances = Map.of();
  public Map<DamageType, Integer> baseReductions = Map.of();

  public float attackCooldownMs = 1000;
  public int attackDamageMelee = 1;
  public float attackRangeMelee = DEFAULT_MELEE_RANGE;
  public long lastAttackTimeMs;
  public boolean consumesAmmunition = true;

  public boolean isBlocking;
  public long blockRaisedAtMs;
  public long blockCooldownUntilMs;

  public String targetActorId;
  public final ThreatTable threatTable = new ThreatTable();

  public LootTable lootTable = LootTable.EMPTY;

  public boolean inventoryDirty = true;
  public Inventory inventory = new Inventory(DEFAULT_INVENTORY_CAPACITY);
  public EquipmentLoadout equipment = new InPlaceEquipmentLoadout(inventory);

  public String color;
  public String spriteId;
  public float renderWidth = DEFAULT_SIZE;
  public float renderHeight = DEFAULT_SIZE;
  public SpriteAnchor spriteAnchor = SpriteAnchor.BOTTOM_CENTER;

  private final ActiveEffectContainer activeEffects = new ActiveEffectContainer();
  private final AbilityCooldownTracker abilityCooldowns = new AbilityCooldownTracker();

  public Actor() {}

  @Override
  public String id() {
    return id;
  }

  public Actor unstuck() {
    return respawn();
  }

  public boolean isPlayerActor() {
    return factions.contains("player");
  }

  public void updateController(GameState gameState, long nowMs) {
    controller.update(gameState, this, nowMs);
  }

  @Override
  public String mapId() {
    return mapId;
  }

  @Override
  public float x() {
    return x;
  }

  @Override
  public float y() {
    return y;
  }

  @Override
  public float width() {
    return width;
  }

  @Override
  public float height() {
    return height;
  }

  public float centerX() {
    return x + (width / 2f);
  }

  public float centerY() {
    return y + (height / 2f);
  }

  public boolean isAlive() {
    return hitPoints > 0;
  }

  public boolean isReadyToRespawn(long nowMs) {
    return !isAlive() && nowMs >= respawnAtMs;
  }

  public void defeat(long respawnTimeMs) {
    resetState();

    this.hitPoints = 0;
    this.respawnAtMs = respawnTimeMs + respawnDelayMs;
  }

  public Actor respawn() {
    respawnAt(spawnX, spawnY);
    return this;
  }

  public void respawnAt(float spawnX, float spawnY) {
    this.mapId = spawnMapId;
    this.x = spawnX;
    this.y = spawnY;
    this.facing = CardinalDirection.DOWN;

    resetState();

    this.hitPoints = this.hitPointsMaximum;
    this.respawnAtMs = 0L;
  }

  private void resetState() {
    this.velocityX = 0;
    this.velocityY = 0;

    this.openContainerPropId = null;
    this.activeStationPropId = null;

    stopBlocking();
    this.blockCooldownUntilMs = 0L;
    clearTarget();
    this.activeEffects.clear();
    this.abilityCooldowns.clear();
  }

  public Actor withId(String id) {
    this.id = id;
    return this;
  }

  public Actor withName(String name) {
    this.name = name;
    return this;
  }

  public Actor withSpriteId(String spriteId) {
    this.spriteId = spriteId;
    return this;
  }

  public Actor withColor(String color) {
    this.color = color;
    return this;
  }

  public Actor withFactions(FactionMembership factions) {
    this.factions = factions;
    return this;
  }

  public Actor withController(ActorController controller) {
    this.controller = controller;
    return this;
  }

  public Actor withRespawnDelayMs(long respawnDelayMs) {
    this.respawnDelayMs = respawnDelayMs;
    return this;
  }

  public Actor withSpawnX(float spawnX) {
    this.spawnX = spawnX;
    return this;
  }

  public Actor withSpawnY(float spawnY) {
    this.spawnY = spawnY;
    return this;
  }

  public Actor withSpawnMapId(String spawnMapId) {
    this.spawnMapId = spawnMapId;
    return this;
  }

  public Actor withRespawnAtMs(long respawnAtMs) {
    this.respawnAtMs = respawnAtMs;
    return this;
  }

  public Actor withX(float x) {
    this.x = x;
    return this;
  }

  public Actor withY(float y) {
    this.y = y;
    return this;
  }

  public Actor withMapId(String mapId) {
    this.mapId = mapId;
    return this;
  }

  public Actor withVelocityX(float velocityX) {
    this.velocityX = velocityX;
    return this;
  }

  public Actor withVelocityY(float velocityY) {
    this.velocityY = velocityY;
    return this;
  }

  public Actor withFacing(CardinalDirection facing) {
    this.facing = facing;
    return this;
  }

  public Actor withWidth(float width) {
    this.width = width;
    return this;
  }

  public Actor withHeight(float height) {
    this.height = height;
    return this;
  }

  public Actor withHitPoints(int hitPoints) {
    this.hitPoints = hitPoints;
    return this;
  }

  public Actor withHitPointsMaximum(int hitPointsMaximum) {
    this.hitPointsMaximum = hitPointsMaximum;
    return this;
  }

  public Actor withLastAttackTimeMs(long lastAttackTimeMs) {
    this.lastAttackTimeMs = lastAttackTimeMs;
    return this;
  }

  public boolean consumesAmmunition() {
    return consumesAmmunition;
  }

  public Actor withConsumesAmmunition(boolean consumesAmmunition) {
    this.consumesAmmunition = consumesAmmunition;
    return this;
  }

  public String getTargetActorId() {
    return targetActorId;
  }

  public void setTargetActorId(String targetActorId) {
    this.targetActorId = targetActorId;
  }

  public Actor withTargetActorId(String targetActorId) {
    this.targetActorId = targetActorId;
    return this;
  }

  public void clearTarget() {
    this.targetActorId = null;
    this.threatTable.clear();
  }

  @Override
  public void moveTo(String mapId, float x, float y) {
    this.mapId = mapId;
    this.x = x;
    this.y = y;
  }

  @Override
  public boolean canGenerateMaps() {
    return true;
  }

  public String getName() {
    return name;
  }

  public FactionMembership getFactions() {
    return factions;
  }

  public ActorController getController() {
    return controller;
  }

  public float getSpawnX() {
    return spawnX;
  }

  public float getSpawnY() {
    return spawnY;
  }

  public String getSpawnMapId() {
    return spawnMapId;
  }

  public long getRespawnDelayMs() {
    return respawnDelayMs;
  }

  public long getRespawnAtMs() {
    return respawnAtMs;
  }

  public float getX() {
    return x;
  }

  public float getY() {
    return y;
  }

  public String getMapId() {
    return mapId;
  }

  public float getVelocityX() {
    return velocityX;
  }

  public float getVelocityY() {
    return velocityY;
  }

  public CardinalDirection getFacing() {
    return facing;
  }

  public float getWidth() {
    return width;
  }

  public float getHeight() {
    return height;
  }

  public String getColor() {
    return color;
  }

  public float getMoveSpeed() {
    return moveSpeed;
  }

  public Actor withMoveSpeed(float moveSpeed) {
    this.moveSpeed = moveSpeed;
    return this;
  }

  public MovementStyle getMovementStyle() {
    return movementStyle;
  }

  public Actor withMovementStyle(MovementStyle movementStyle) {
    this.movementStyle = movementStyle != null ? movementStyle : MovementStyle.WalkingMovement.INSTANCE;
    return this;
  }

  public void setLastWarpTileKey(String lastWarpTileKey) {
    this.lastWarpTileKey = lastWarpTileKey;
  }

  public String getLastWarpTileKey() {
    return lastWarpTileKey;
  }

  public void clearWarpCooldownTile() {
    setLastWarpTileKey(null);
  }

  public boolean isMoving() {
    return isAlive()
        && !(movementStyle instanceof MovementStyle.StationaryMovement)
        && (velocityX != 0f || velocityY != 0f);
  }

  public float getInteractionReach() {
    return interactionReach;
  }

  public Actor withInteractionReach(float interactionReach) {
    this.interactionReach = interactionReach;
    return this;
  }

  public int getHitPoints() {
    return hitPoints;
  }

  public int getHitPointsMaximum() {
    return hitPointsMaximum;
  }

  public Map<DamageType, Integer> getBaseDeflections() {
    return baseDeflections;
  }

  public int baseDeflectionFor(DamageType damageType) {
    if (damageType == null || baseDeflections == null) {
      return 0;
    }
    return baseDeflections.getOrDefault(damageType, 0);
  }

  public Actor withBaseDeflections(Map<DamageType, Integer> baseDeflections) {
    this.baseDeflections = baseDeflections == null ? Map.of() : Map.copyOf(baseDeflections);
    return this;
  }

  public Map<DamageType, Integer> getBaseResistances() {
    return baseResistances;
  }

  public int baseResistanceFor(DamageType damageType) {
    if (damageType == null || baseResistances == null) {
      return 0;
    }
    return baseResistances.getOrDefault(damageType, 0);
  }

  public Actor withBaseResistances(Map<DamageType, Integer> baseResistances) {
    this.baseResistances = baseResistances == null ? Map.of() : Map.copyOf(baseResistances);
    return this;
  }

  public Map<DamageType, Integer> getBaseReductions() {
    return baseReductions;
  }

  public int baseReductionFor(DamageType damageType) {
    if (damageType == null || baseReductions == null) {
      return 0;
    }
    return baseReductions.getOrDefault(damageType, 0);
  }

  public Actor withBaseReductions(Map<DamageType, Integer> baseReductions) {
    this.baseReductions = baseReductions == null ? Map.of() : Map.copyOf(baseReductions);
    return this;
  }

  public float getAttackRangeMelee() {
    return attackRangeMelee;
  }

  public int getAttackDamageMelee() {
    return attackDamageMelee;
  }

  public float getAttackCooldownMs() {
    return attackCooldownMs;
  }

  public Actor withAttackCooldownMs(float attackCooldownMs) {
    this.attackCooldownMs = attackCooldownMs;
    return this;
  }

  public long getLastAttackTimeMs() {
    return lastAttackTimeMs;
  }

  public Actor withAttackRangeMelee(float attackRangeMelee) {
    this.attackRangeMelee = attackRangeMelee;
    return this;
  }

  public Actor withAttackDamageMelee(int attackDamageMelee) {
    this.attackDamageMelee = attackDamageMelee;
    return this;
  }

  public boolean canBlock(long nowMs) {
    return isAlive()
        && nowMs >= blockCooldownUntilMs
        && equipment.equippedBlockProfile().isPresent();
  }

  public boolean isBlocking() {
    return isBlocking && isAlive() && equipment.equippedBlockProfile().isPresent();
  }

  public void stopBlocking() {
    isBlocking = false;
  }

  public void raiseShield(long nowMs) {
    if (isBlocking || !canBlock(nowMs)) {
      return;
    }
    this.isBlocking = true;
    this.blockRaisedAtMs = nowMs;
  }

  public void lowerShield(long nowMs, long recoveryMs) {
    if (!this.isBlocking) {
      return;
    }
    this.isBlocking = false;
    this.blockCooldownUntilMs = Math.max(this.blockCooldownUntilMs, nowMs + recoveryMs);
  }

  public boolean isParrying(long nowMs) {
    return isBlocking() && (nowMs - blockRaisedAtMs) <= PARRY_WINDOW_MS;
  }

  public float effectiveMoveSpeedMultiplier() {
    return (!isBlocking() ? 1.0f : equipment.equippedBlockProfile()
        .map(BlockProfile::moveSpeedMultiplier)
        .orElse(1.0f)) * activeEffects.moveSpeedMultiplier();
  }

  public void applyParryHaste(float baseCooldownMs, long nowMs) {
    if (baseCooldownMs <= 0f) {
      return;
    }
    float elapsedMs = Math.max(0f, nowMs - this.lastAttackTimeMs);
    float remainingMs = Math.max(0f, baseCooldownMs - elapsedMs);
    float minimumRemainingMs = baseCooldownMs * PARRY_HASTE_MINIMUM_REMAINING_RATIO;
    if (remainingMs <= minimumRemainingMs) {
      return;
    }
    float reducedRemainingMs = Math.max(
        minimumRemainingMs,
        remainingMs * (1f - PARRY_HASTE_REDUCTION_RATIO)
    );
    this.lastAttackTimeMs = nowMs - Math.round(baseCooldownMs - reducedRemainingMs);
  }

  public Inventory getInventory() {
    return inventory;
  }

  public Actor withInventory(Inventory inventory) {
    if (inventory != null) {
      this.inventory = inventory;
    }
    return this;
  }

  public EquipmentLoadout getEquipment() {
    return equipment;
  }

  public Actor withEquipment(EquipmentLoadout equipment) {
    if (equipment != null) {
      this.equipment = equipment;
    }
    return this;
  }

  public LootTable getLootTable() {
    return lootTable;
  }

  public Actor withLootTable(LootTable lootTable) {
    this.lootTable = lootTable;
    return this;
  }

  public boolean hasDirtyInventory() {
    return inventoryDirty;
  }

  public String getSpriteId() {
    return spriteId;
  }

  public float getRenderWidth() {
    return renderWidth;
  }

  public Actor withRenderWidth(float renderWidth) {
    this.renderWidth = renderWidth;
    return this;
  }

  public float getRenderHeight() {
    return renderHeight;
  }

  public Actor withRenderHeight(float renderHeight) {
    this.renderHeight = renderHeight;
    return this;
  }

  public SpriteAnchor getSpriteAnchor() {
    return spriteAnchor;
  }

  public void setSpriteAnchor(SpriteAnchor anchor) {
    this.spriteAnchor = anchor;
  }

  public Actor withSpriteAnchor(SpriteAnchor spriteAnchor) {
    this.spriteAnchor = spriteAnchor;
    return this;
  }

  @Nullable
  public String resolveBlockingSpriteId() {
    return isBlocking()
        ? resolveBlockingSpriteId(EquipmentSlot.HAND_MAIN)
        .or(() -> resolveBlockingSpriteId(EquipmentSlot.HAND_OFF))
        .orElse(null)
        : null;
  }

  private @NonNull Optional<String> resolveBlockingSpriteId(EquipmentSlot slot) {
    return getEquipment()
        .itemInSlot(slot)
        .map(ItemStack::item)
        .filter(item -> item.blockProfile() != null)
        .map(ItemDefinition::spriteId);
  }

  @Override
  public boolean canReceiveEffects() {
    return isAlive();
  }

  @Override
  public ActiveEffectContainer activeEffects() {
    return activeEffects;
  }

  public AbilityCooldownTracker abilityCooldowns() {
    return abilityCooldowns;
  }
}
