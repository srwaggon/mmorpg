package com.github.srwaggon.mmorpg.prop;

import com.github.srwaggon.mmorpg.effect.ActiveEffectContainer;
import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.prop.collision.CollisionProfile;
import com.github.srwaggon.mmorpg.prop.deplete.DepletionMode;
import com.github.srwaggon.mmorpg.prop.deplete.DepletionProfile;
import com.github.srwaggon.mmorpg.prop.destruct.DestructibleProfile;
import com.github.srwaggon.mmorpg.prop.door.DoorProfile;
import com.github.srwaggon.mmorpg.prop.harvest.HarvestableProfile;
import com.github.srwaggon.mmorpg.prop.lock.LockProfile;
import com.github.srwaggon.mmorpg.prop.shrine.ShrineProfile;
import com.github.srwaggon.mmorpg.prop.trigger.TriggerProfile;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SimpleSizedMovable;
import com.github.srwaggon.mmorpg.world.entity.EffectReceiver;
import com.github.srwaggon.mmorpg.world.entity.Identifiable;
import com.github.srwaggon.mmorpg.world.entity.Positioned;
import com.github.srwaggon.mmorpg.world.entity.Sized;
import com.github.srwaggon.mmorpg.world.entity.WorldEntity;

import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class Prop implements Identifiable<String>, WorldEntity, Positioned, EffectReceiver {

  private final String id;
  private final String mapId;
  private PropDefinition definition;
  private final float x;
  private final float y;
  private final @Nullable String customText;
  private boolean active = true;
  private boolean depleted = false;
  private @Nullable DepletionProfile activeDepletionProfile;
  private @Nullable Long respawnAtEpochMs;
  private int remainingCharges;
  private int currentHitPoints;
  private @Nullable Inventory containerInventory;
  private boolean open = false;
  private @Nullable Long autoCloseAtEpochMs;
  private @Nullable Long cooldownUntilEpochMs;
  private final PropLifecycle lifecycle;
  private int remainingTriggers;
  private long armedAtEpochMs;
  private long nextPulseAtEpochMs;
  private boolean locked = false;
  private boolean autoRelockEnabled = false;
  private ActiveEffectContainer activeEffectContainer = new ActiveEffectContainer();

  public Prop(
      String id,
      String mapId,
      PropDefinition definition,
      float x,
      float y,
      @Nullable String customText
  ) {
    this(id, mapId, definition, x, y, customText, PropLifecycle.permanent());
  }

  public Prop(
      String id,
      String mapId,
      PropDefinition definition,
      float x,
      float y,
      @Nullable String customText,
      PropLifecycle lifecycle
  ) {
    this.id = Objects.requireNonNull(id, "id must not be null");
    this.mapId = Objects.requireNonNull(mapId, "mapId must not be null");
    this.definition = Objects.requireNonNull(definition, "definition must not be null");
    this.x = x;
    this.y = y;
    this.customText = customText;
    this.lifecycle = lifecycle != null ? lifecycle : PropLifecycle.permanent();
    resetCapabilities();
    containerInventory = definition.containerProfile() != null
        ? new Inventory(definition.containerProfile().capacity())
        : null;
  }

  private void resetCapabilities() {
    HarvestableProfile harvestable = definition.harvestableProfile();
    this.remainingCharges = harvestable != null ? harvestable.maxCharges() : 0;

    DestructibleProfile destructible = definition.destructibleProfile();
    this.currentHitPoints = destructible != null ? destructible.maxHitPoints() : 0;

    DoorProfile door = definition.doorProfile();
    this.open = door != null && door.startsOpen();
    this.autoCloseAtEpochMs = null;
    this.cooldownUntilEpochMs = null;

    TriggerProfile trigger = definition.triggerProfile();
    this.remainingTriggers = trigger != null ? trigger.maxTriggers() : 0;
    long baseSpawnMs = lifecycle.spawnedAtEpochMs() != null ? lifecycle.spawnedAtEpochMs() : 0L;
    this.armedAtEpochMs = trigger != null ? baseSpawnMs + trigger.armingDelayMs() : 0L;
    this.nextPulseAtEpochMs = trigger != null
        ? Math.max(this.armedAtEpochMs, baseSpawnMs + trigger.pulseIntervalMs())
        : 0L;

    LockProfile lock = definition.lockProfile();
    this.locked = lock != null;
    this.autoRelockEnabled = lock != null && lock.autoRelockOnClose();
  }

  public String id() {return id;}

  public String mapId() {return mapId;}

  public PropDefinition definition() {return definition;}

  public float x() {return x;}

  public float y() {return y;}

  public Optional<String> customText() {return Optional.ofNullable(customText);}

  public boolean isActive() {return active;}

  public boolean isDepleted() {return depleted;}

  public void setActive(boolean active) {
    this.active = active;
  }

  public boolean isVisible() {
    if (active) {
      return true;
    }
    return depleted
        && activeDepletionProfile != null
        && activeDepletionProfile.mode() == DepletionMode.SWITCH_SPRITE;
  }

  public String activeSpriteId() {
    if (depleted
        && activeDepletionProfile != null
        && activeDepletionProfile.mode() == DepletionMode.SWITCH_SPRITE
        && activeDepletionProfile.depletedSpriteId() != null) {
      return activeDepletionProfile.depletedSpriteId();
    }
    DoorProfile door = definition.doorProfile();
    if (door != null && open) {
      return door.openSpriteId();
    }
    ShrineProfile shrine = definition.shrineProfile();
    if (shrine != null && cooldownUntilEpochMs != null && shrine.cooldownSpriteId() != null) {
      return shrine.cooldownSpriteId();
    }
    return definition.spriteId();
  }

  public boolean blocksWalking() {
    if (!definition.hasSolidCollision()) {
      return false;
    }
    DoorProfile door = definition.doorProfile();
    if (door != null && open) {
      return door.blocksWalkingWhenOpen();
    }
    if (active) {
      return true;
    }
    return depleted
        && activeDepletionProfile != null
        && activeDepletionProfile.mode() == DepletionMode.SWITCH_SPRITE
        && activeDepletionProfile.blocksWalkingWhenDepleted();
  }

  public boolean blocksProjectiles() {
    CollisionProfile profile = definition.collisionProfile();
    if (!active || profile == null || !profile.blocksProjectiles()) {
      return false;
    }
    DoorProfile door = definition.doorProfile();
    if (door != null && open) {
      return door.blocksProjectilesWhenOpen();
    }
    return true;
  }

  public Optional<Sized> walkingCollisionBounds() {
    if (!blocksWalking()) {
      return Optional.empty();
    }
    return Optional.of(computeCollisionBounds());
  }

  public Optional<Sized> activeWalkingCollisionBounds() {
    if (!definition.hasSolidCollision()) {
      return Optional.empty();
    }
    return Optional.of(computeCollisionBounds());
  }

  public Optional<Sized> projectileCollisionBounds() {
    if (!blocksProjectiles()) {
      return Optional.empty();
    }
    return Optional.of(computeCollisionBounds());
  }

  public void consumeCharge(DepletionProfile depletionProfile, long nowMs) {
    if (remainingCharges > 0) {
      remainingCharges -= 1;
    }
    if (remainingCharges <= 0) {
      deplete(depletionProfile, nowMs);
    }
  }

  public boolean applyDamage(int damage, DepletionProfile depletionProfile, long nowMs) {
    currentHitPoints = Math.max(0, currentHitPoints - Math.max(0, damage));
    if (currentHitPoints <= 0) {
      deplete(depletionProfile, nowMs);
      return true;
    }
    return false;
  }

  public void deplete(DepletionProfile depletionProfile, long nowMs) {
    this.active = false;
    this.depleted = true;
    this.activeDepletionProfile = depletionProfile;
    this.respawnAtEpochMs = depletionProfile.canRespawn()
        ? nowMs + depletionProfile.respawnDurationMs()
        : null;
  }

  public boolean isReadyToRespawn(long nowMs) {
    return depleted && respawnAtEpochMs != null && nowMs >= respawnAtEpochMs;
  }

  public void restore() {
    boolean wasUnlocked = !this.locked;
    this.active = true;
    this.depleted = false;
    this.activeDepletionProfile = null;
    this.respawnAtEpochMs = null;
    resetCapabilities();

    if (wasUnlocked && definition.lockProfile() != null && !definition.lockProfile().relockOnRespawn()) {
      this.locked = false;
    }
  }

  private Sized computeCollisionBounds() {
    CollisionProfile profile = Objects.requireNonNull(definition.collisionProfile());
    return new SimpleSizedMovable(
        mapId,
        x + profile.offsetX(),
        y + profile.offsetY(),
        profile.width(),
        profile.height()
    );
  }

  public PropPlacement toPlacement() {
    return new PropPlacement(id, definition.id(), x, y, customText);
  }

  public Optional<Inventory> containerInventory() {
    return Optional.ofNullable(containerInventory);
  }

  public void refreshDefinition(PropDefinition updatedDefinition) {
    if (updatedDefinition == null || !updatedDefinition.id().equals(this.definition.id())) {
      return;
    }
    this.definition = updatedDefinition;
    restore();

    if (updatedDefinition.containerProfile() != null) {
      int newCapacity = updatedDefinition.containerProfile().capacity();
      if (this.containerInventory == null || this.containerInventory.capacity() != newCapacity) {
        this.containerInventory = new Inventory(newCapacity);
      }
    } else {
      this.containerInventory = null;
    }
  }

  public boolean isOpen() {
    return open;
  }

  public boolean toggleDoor(long nowMs) {
    DoorProfile door = definition.doorProfile();
    if (door == null || !active) {
      return false;
    }
    this.open = !this.open;
    if (this.open && door.autoCloseAfterMs() != null) {
      this.autoCloseAtEpochMs = nowMs + door.autoCloseAfterMs();
    } else {
      this.autoCloseAtEpochMs = null;
    }
    return true;
  }

  public boolean isReadyToAutoClose(long nowMs) {
    return open && autoCloseAtEpochMs != null && nowMs >= autoCloseAtEpochMs;
  }

  public void closeDoor() {
    this.open = false;
    this.autoCloseAtEpochMs = null;
  }

  public boolean isShrineReady(long nowMs) {
    return cooldownUntilEpochMs == null || nowMs >= cooldownUntilEpochMs;
  }

  public long remainingShrineCooldownMs(long nowMs) {
    if (cooldownUntilEpochMs == null || nowMs >= cooldownUntilEpochMs) {
      return 0L;
    }
    return cooldownUntilEpochMs - nowMs;
  }

  public void triggerShrineCooldown(long nowMs) {
    ShrineProfile shrine = definition.shrineProfile();
    if (shrine != null && shrine.cooldownMs() > 0) {
      this.cooldownUntilEpochMs = nowMs + shrine.cooldownMs();
    }
  }

  public void tickCooldowns(long nowMs) {
    if (cooldownUntilEpochMs != null && nowMs >= cooldownUntilEpochMs) {
      this.cooldownUntilEpochMs = null;
    }
  }

  public Optional<String> ownerActorId() {
    return Optional.ofNullable(lifecycle.ownerActorId());
  }

  public boolean isEphemeral() {
    return lifecycle.ephemeral();
  }

  public boolean isExpired(long nowMs) {
    return lifecycle.expiresAtEpochMs() != null && nowMs >= lifecycle.expiresAtEpochMs();
  }

  public boolean isArmed(long nowMs) {
    return active && nowMs >= armedAtEpochMs;
  }

  public boolean isPulseReady(long nowMs) {
    TriggerProfile trigger = definition.triggerProfile();
    return trigger != null
        && trigger.mode() == TriggerProfile.TriggerMode.PERIODIC_PULSE
        && isArmed(nowMs)
        && nowMs >= nextPulseAtEpochMs;
  }

  public void advancePulse(long nowMs) {
    TriggerProfile trigger = definition.triggerProfile();
    if (trigger != null && trigger.pulseIntervalMs() > 0) {
      this.nextPulseAtEpochMs = nowMs + trigger.pulseIntervalMs();
    }
  }

  /**
   * Consumes one trigger charge if limited. Returns true if the prop should now despawn.
   */
  public boolean consumeTriggerCharge(long nowMs) {
    TriggerProfile trigger = definition.triggerProfile();
    if (trigger == null) {
      return false;
    }
    if (trigger.maxTriggers() > 0) {
      remainingTriggers = Math.max(0, remainingTriggers - 1);
      if (remainingTriggers <= 0) {
        this.active = false;
        this.depleted = true;
        return trigger.despawnWhenDepleted();
      }
    }
    if (trigger.pulseIntervalMs() > 0) {
      this.armedAtEpochMs = nowMs + trigger.pulseIntervalMs();
    }
    return false;
  }

  public boolean isLocked() {
    return locked && definition.lockProfile() != null;
  }

  public void unlock() {
    this.locked = false;
  }

  public void lock() {
    if (definition.lockProfile() != null) {
      this.locked = true;
    }
  }

  public boolean isAutoRelockEnabled() {
    return definition.lockProfile() != null && autoRelockEnabled;
  }

  public void setAutoRelockEnabled(boolean enabled) {
    if (definition.lockProfile() != null) {
      this.autoRelockEnabled = enabled;
    }
  }

  public boolean canOwnerConfigureAutoRelock(String actorId) {
    LockProfile lock = definition.lockProfile();
    return lock != null
        && lock.canOwnerSetAutoRelock()
        && actorId != null
        && actorId.equals(ownerActorId().orElse(null));
  }

  @Override
  public boolean canReceiveEffects() {
    return active && definition.destructibleProfile() != null;
  }

  @Override
  public ActiveEffectContainer activeEffects() {
    return activeEffectContainer;
  }

}
