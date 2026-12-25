package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.persistence.Identifiable;
import com.github.srwaggon.mmorpg.simulation.movement.MovementStyle;

public class PlayerProfile implements Identifiable<String> {

  private String id;
  private String name;
  private String mapId;
  private float x;
  private float y;
  private float width;
  private float height;
  private String color;
  private String spriteId;
  private float renderWidth;
  private float renderHeight;
  private SpriteAnchor spriteAnchor;
  private String spawnMapId;
  private float spawnX;
  private float spawnY;
  private int hitPoints;
  private int hitPointsMaximum;
  private FactionMembership factions;

  public PlayerProfile() {}

  public static PlayerProfile fromActor(Actor actor) {
    PlayerProfile profile = new PlayerProfile();
    profile.id = actor.id;
    profile.name = actor.name;
    profile.color = actor.color;
    profile.mapId = actor.mapId;
    profile.x = actor.x;
    profile.y = actor.y;
    profile.width = actor.width;
    profile.height = actor.height;
    profile.spriteId = actor.spriteId;
    profile.renderWidth = actor.renderWidth;
    profile.renderHeight = actor.renderHeight;
    profile.spriteAnchor = actor.spriteAnchor;
    profile.spawnMapId = actor.spawnMapId;
    profile.spawnX = actor.spawnX;
    profile.spawnY = actor.spawnY;
    profile.hitPoints = actor.hitPoints;
    profile.hitPointsMaximum = actor.hitPointsMaximum;
    profile.factions = actor.factions;
    profile.moveSpeed = actor.moveSpeed;
    profile.movementStyle = actor.movementStyle;

    if (actor.isAlive()) {
      profile.mapId = actor.mapId;
      profile.x = actor.x;
      profile.y = actor.y;
      profile.hitPoints = actor.hitPoints;
    } else {
      profile.mapId = actor.spawnMapId;
      profile.x = actor.spawnX;
      profile.y = actor.spawnY;
      profile.hitPoints = actor.hitPointsMaximum;
    }
    return profile;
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

  public float moveSpeed = Actor.DEFAULT_MOVE_SPEED;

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
  private MovementStyle movementStyle = MovementStyle.WalkingMovement.INSTANCE;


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
}
