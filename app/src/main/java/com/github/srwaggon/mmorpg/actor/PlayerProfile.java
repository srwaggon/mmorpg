package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.stack.SavedItemStack;
import com.github.srwaggon.mmorpg.persistence.Identifiable;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;
import com.github.srwaggon.mmorpg.simulation.movement.MovementStyle;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class PlayerProfile implements Identifiable<String> {

  public static final int DEFAULT_SIZE = 24;
  public static final int DEFAULT_RENDER_SIZE = 32;
  public static final String DEFAULT_SPRITE_ID = "rabbit";
  public static final String DEFAULT_SPAWN_MAP = "starter-arena";
  public static final float DEFAULT_SPAWN_X = 380f;
  public static final float DEFAULT_SPAWN_Y = 280f;
  public static final int DEFAULT_MAX_HP = 20;
  public static final long DEFAULT_RESPAWN_DELAY_MS = 10000L;
  private static final String[] COLORS = {"#4ade80", "#60a5fa", "#f87171", "#fbbf24", "#c084fc"};

  private String id;
  private String name;
  private FactionMembership factions;

  private String spawnMapId;
  private float spawnX;
  private float spawnY;
  private long respawnDelayMs;

  private String mapId;
  private float x;
  private float y;

  public float moveSpeed = Actor.DEFAULT_MOVE_SPEED;
  private MovementStyle movementStyle = MovementStyle.WalkingMovement.INSTANCE;

  private float width;
  private float height;

  private int hitPoints;
  private int hitPointsMaximum;
  private Map<DamageType, Integer> baseDeflections = new EnumMap<>(DamageType.class);
  private Map<DamageType, Integer> baseResistances = new EnumMap<>(DamageType.class);
  private Map<DamageType, Integer> baseReductions = new EnumMap<>(DamageType.class);

  private List<SavedItemStack> inventorySlots = new ArrayList<>();

  private Map<EquipmentSlot, String> equippedItemIds = new EnumMap<>(EquipmentSlot.class);
  private Map<EquipmentSlot, Integer> equippedBagSlots = new EnumMap<>(EquipmentSlot.class);

  private String color;
  private String spriteId;
  private float renderWidth;
  private float renderHeight;
  private SpriteAnchor spriteAnchor;

  public PlayerProfile() {}

  static PlayerProfile createDefaultProfile() {
    PlayerProfile profile = new PlayerProfile();
    profile.setId(null);
    profile.setName(null);
    profile.setFactions(FactionMembership.of("player"));

    profile.setSpawnMapId(DEFAULT_SPAWN_MAP);
    profile.setSpawnX(DEFAULT_SPAWN_X);
    profile.setSpawnY(DEFAULT_SPAWN_Y);
    profile.setRespawnDelayMs(DEFAULT_RESPAWN_DELAY_MS);

    profile.setMapId(DEFAULT_SPAWN_MAP);
    profile.setX(DEFAULT_SPAWN_X);
    profile.setY(DEFAULT_SPAWN_Y);
    profile.setWidth(DEFAULT_SIZE);
    profile.setHeight(DEFAULT_SIZE);

    profile.setHitPointsMaximum(DEFAULT_MAX_HP);
    profile.setHitPoints(DEFAULT_MAX_HP);
    profile.setBaseDeflections(Map.of());
    profile.setBaseResistances(Map.of());
    profile.setBaseReductions(Map.of());

    profile.setMoveSpeed(Actor.DEFAULT_MOVE_SPEED);
    profile.setMovementStyle(MovementStyle.WalkingMovement.INSTANCE);

    profile.setSpriteId(DEFAULT_SPRITE_ID);
    profile.setColor(randomColor());
    profile.setRenderHeight(DEFAULT_RENDER_SIZE);
    profile.setRenderWidth(DEFAULT_RENDER_SIZE);

    return profile;
  }

  private static String randomColor() {
    return COLORS[ThreadLocalRandom.current().nextInt(COLORS.length)];
  }

  @Override
  public String getId() {
    return id;
  }

  @Override
  public void setId(String id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getColor() {
    return color;
  }

  public void setColor(String color) {
    this.color = color;
  }

  public String getMapId() {
    return mapId;
  }

  public void setMapId(String mapId) {
    this.mapId = mapId;
  }

  public String getSpawnMapId() {
    return spawnMapId;
  }

  public void setSpawnMapId(String spawnMapId) {
    this.spawnMapId = spawnMapId;
  }

  public float getX() {
    return x;
  }

  public void setX(float x) {
    this.x = x;
  }

  public float getY() {
    return y;
  }

  public void setY(float y) {
    this.y = y;
  }

  public float getWidth() {
    return width;
  }

  public void setWidth(float width) {
    this.width = width;
  }

  public float getHeight() {
    return height;
  }

  public void setHeight(float height) {
    this.height = height;
  }

  public float getSpawnX() {
    return spawnX;
  }

  public void setSpawnX(float spawnX) {
    this.spawnX = spawnX;
  }

  public float getSpawnY() {
    return spawnY;
  }

  public void setSpawnY(float spawnY) {
    this.spawnY = spawnY;
  }

  public long getRespawnDelayMs() {
    return respawnDelayMs;
  }

  public void setRespawnDelayMs(long respawnDelayMs) {
    this.respawnDelayMs = respawnDelayMs;
  }

  public int getHitPoints() {
    return hitPoints;
  }

  public void setHitPoints(int hitPoints) {
    this.hitPoints = hitPoints;
  }

  public int getHitPointsMaximum() {
    return hitPointsMaximum;
  }

  public void setHitPointsMaximum(int hitPointsMaximum) {
    this.hitPointsMaximum = hitPointsMaximum;
  }

  public Map<DamageType, Integer> getBaseDeflections() {
    return baseDeflections;
  }

  public void setBaseDeflections(Map<DamageType, Integer> baseDeflections) {
    this.baseDeflections = baseDeflections == null || baseDeflections.isEmpty()
        ? new EnumMap<>(DamageType.class)
        : new EnumMap<>(baseDeflections);
  }

  public Map<DamageType, Integer> getBaseResistances() {
    return baseResistances;
  }

  public void setBaseResistances(Map<DamageType, Integer> baseResistances) {
    this.baseResistances = baseResistances == null || baseResistances.isEmpty() ? new EnumMap<>(DamageType.class) : new EnumMap<>(baseResistances);
  }

  public Map<DamageType, Integer> getBaseReductions() {
    return baseReductions;
  }

  public void setBaseReductions(Map<DamageType, Integer> baseReductions) {
    this.baseReductions = baseReductions == null || baseReductions.isEmpty()
        ? new EnumMap<>(DamageType.class)
        : new EnumMap<>(baseReductions);
  }

  public String getSpriteId() {
    return spriteId;
  }

  public void setSpriteId(String spriteId) {
    this.spriteId = spriteId;
  }

  public float getRenderWidth() {
    return renderWidth;
  }

  public void setRenderWidth(float renderWidth) {
    this.renderWidth = renderWidth;
  }

  public float getRenderHeight() {
    return renderHeight;
  }

  public void setRenderHeight(float renderHeight) {
    this.renderHeight = renderHeight;
  }

  public SpriteAnchor getSpriteAnchor() {
    return spriteAnchor;
  }

  public void setSpriteAnchor(SpriteAnchor spriteAnchor) {
    this.spriteAnchor = spriteAnchor;
  }

  public FactionMembership getFactions() {
    return factions;
  }

  public void setFactions(FactionMembership factions) {
    this.factions = factions;
  }

  public float getMoveSpeed() {
    return moveSpeed;
  }

  public void setMoveSpeed(float moveSpeed) {
    this.moveSpeed = moveSpeed;
  }

  public PlayerProfile withMoveSpeed(float moveSpeed) {
    this.moveSpeed = moveSpeed;
    return this;
  }

  public MovementStyle getMovementStyle() {
    return movementStyle;
  }

  public void setMovementStyle(MovementStyle movementStyle) {
    this.movementStyle = movementStyle;
  }

  public PlayerProfile withMovementStyle(MovementStyle movementStyle) {
    this.movementStyle = movementStyle != null ? movementStyle : MovementStyle.WalkingMovement.INSTANCE;
    return this;
  }
  public List<SavedItemStack> getInventorySlots() {
    return inventorySlots;
  }

  public void setInventorySlots(List<SavedItemStack> inventorySlots) {
    this.inventorySlots = inventorySlots;
  }

  public Map<EquipmentSlot, String> getEquippedItemIds() {
    return equippedItemIds;
  }

  public void setEquippedItemIds(Map<EquipmentSlot, String> equippedItemIds) {
    this.equippedItemIds = equippedItemIds;
  }

  public Map<EquipmentSlot, Integer> getEquippedBagSlots() {
    return equippedBagSlots;
  }

  public void setEquippedBagSlots(Map<EquipmentSlot, Integer> equippedBagSlots) {
    this.equippedBagSlots = equippedBagSlots;
  }
}
