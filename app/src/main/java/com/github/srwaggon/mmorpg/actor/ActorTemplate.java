package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.item.loot.LootDropEntry;
import com.github.srwaggon.mmorpg.persistence.Identifiable;
import com.github.srwaggon.mmorpg.simulation.movement.MovementStyle;

import java.util.List;

public class ActorTemplate implements Identifiable<String> {
  private String id;
  private String name;
  private FactionMembership factions;

  private float width;
  private float height;

  private String spriteId;
  private float renderWidth;
  private float renderHeight;
  private SpriteAnchor spriteAnchor;
  private String color;

  private int hitPointsMaximum;
  private long respawnDelayMs;

  private long attackCooldownMs;
  private int attackDamageMelee;
  private float attackRangeMelee;

  private List<LootDropEntry> lootTable = List.of();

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

  public ActorTemplate withAttackRangeMelee(float attackRangeMelee) {
    this.attackRangeMelee = attackRangeMelee;
    return this;
  }

  public float moveSpeed = Actor.DEFAULT_MOVE_SPEED;

  public float getMoveSpeed() {
    return moveSpeed;
  }

  public ActorTemplate withMoveSpeed(float moveSpeed) {
    this.moveSpeed = moveSpeed;
    return this;
  }

  private MovementStyle movementStyle = MovementStyle.WalkingMovement.INSTANCE;

  public MovementStyle getMovementStyle() {
    return movementStyle;
  }

  public ActorTemplate withMovementStyle(MovementStyle movementStyle) {
    this.movementStyle = movementStyle != null ? movementStyle : MovementStyle.WalkingMovement.INSTANCE;
    return this;
  }

  public List<LootDropEntry> getLootTable() {
    return lootTable;
  }

  public ActorTemplate withLootTable(List<LootDropEntry> lootTable) {
    this.lootTable = lootTable;
    return this;
  }
}
