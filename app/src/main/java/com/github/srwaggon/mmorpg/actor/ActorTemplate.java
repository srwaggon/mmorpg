package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.item.loot.LootDropEntry;
import com.github.srwaggon.mmorpg.persistence.Identifiable;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;
import com.github.srwaggon.mmorpg.simulation.movement.MovementStyle;

import java.util.List;
import java.util.Map;

public class ActorTemplate implements Identifiable<String> {
  private String id;
  private String name;
  private FactionMembership factions;

  private long respawnDelayMs;

  private float width;
  private float height;

  private int hitPointsMaximum;

  private Map<DamageType, Integer> baseDeflections = Map.of();
  private Map<DamageType, Integer> baseResistances = Map.of();
  private Map<DamageType, Integer> baseReductions = Map.of();

  public float moveSpeed = Actor.DEFAULT_MOVE_SPEED;
  private MovementStyle movementStyle = MovementStyle.WalkingMovement.INSTANCE;

  private long attackCooldownMs;
  private int attackDamageMelee;
  private float attackRangeMelee;

  private List<LootDropEntry> lootTable = List.of();

  private String spriteId;
  private float renderWidth;
  private float renderHeight;
  private SpriteAnchor spriteAnchor;
  private String color;

  public ActorTemplate() {}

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

  public String getSpriteId() {
    return spriteId;
  }

  public void setSpriteId(String spriteId) {
    this.spriteId = spriteId;
  }

  public String getColor() {
    return color;
  }

  public void setColor(String color) {
    this.color = color;
  }

  public FactionMembership getFactions() {
    return factions;
  }

  public void setFactions(FactionMembership factions) {
    this.factions = factions;
  }

  public int getHitPointsMaximum() {
    return hitPointsMaximum;
  }

  public void setHitPointsMaximum(int hitPointsMaximum) {
    this.hitPointsMaximum = hitPointsMaximum;
  }

  public long getRespawnDelayMs() {
    return respawnDelayMs;
  }

  public void setRespawnDelayMs(long respawnDelayMs) {
    this.respawnDelayMs = respawnDelayMs;
  }

  public int getAttackDamageMelee() {
    return attackDamageMelee;
  }

  public void setAttackDamageMelee(int attackDamageMelee) {
    this.attackDamageMelee = attackDamageMelee;
  }

  public long getAttackCooldownMs() {
    return attackCooldownMs;
  }

  public void setAttackCooldownMs(long attackCooldownMs) {
    this.attackCooldownMs = attackCooldownMs;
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

  public float getAttackRangeMelee() {
    return attackRangeMelee;
  }

  public void setAttackRangeMelee(float attackRangeMelee) {
    this.attackRangeMelee = attackRangeMelee;
  }

  public float getMoveSpeed() {
    return moveSpeed;
  }

  public void setMoveSpeed(float moveSpeed) {
    this.moveSpeed = moveSpeed;
  }

  public MovementStyle getMovementStyle() {
    return movementStyle;
  }

  public void setMovementStyle(MovementStyle movementStyle) {
    this.movementStyle = movementStyle != null ? movementStyle : MovementStyle.WalkingMovement.INSTANCE;
  }

  public List<LootDropEntry> getLootTable() {
    return lootTable;
  }

  public void setLootTable(List<LootDropEntry> lootTable) {
    this.lootTable = lootTable;
  }

  public Map<DamageType, Integer> getBaseDeflections() {
    return baseDeflections;
  }

  public void setBaseDeflections(Map<DamageType, Integer> baseDeflections) {
    this.baseDeflections = baseDeflections == null ? Map.of() : Map.copyOf(baseDeflections);
  }

  public Map<DamageType, Integer> getBaseResistances() {
    return baseResistances;
  }

  public void setBaseResistances(Map<DamageType, Integer> baseResistances) {
    this.baseResistances = baseResistances == null ? Map.of() : Map.copyOf(baseResistances);
  }

  public Map<DamageType, Integer> getBaseReductions() {
    return baseReductions;
  }

  public void setBaseReductions(Map<DamageType, Integer> baseReductions) {
    this.baseReductions = baseReductions == null ? Map.of() : Map.copyOf(baseReductions);
  }

}
