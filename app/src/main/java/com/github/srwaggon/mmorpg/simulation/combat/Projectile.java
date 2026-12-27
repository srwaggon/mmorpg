package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SizedMovable;
import com.github.srwaggon.mmorpg.world.CardinalDirection;

public class Projectile implements SizedMovable {
  public final String id;
  public final String ownerId;
  public final FactionMembership ownerFactions;
  public final String spriteId;
  public final CardinalDirection facing;
  public final float renderWidth;
  public final float renderHeight;
  public final float width;
  public final float height;
  public final float velocityX;
  public final float velocityY;
  public final int damage;
  public final DamageType damageType;
  public final long expiresAtMs;

  public String mapId;
  public float x;
  public float y;

  public Projectile(String id,
      String ownerId,
      FactionMembership ownerFactions,
      String mapId,
      String spriteId,
      CardinalDirection facing,
      float renderWidth,
      float renderHeight,
      float x,
      float y,
      float width,
      float height,
      float velocityX,
      float velocityY,
      int damage,
      DamageType damageType,
      long expiresAtMs
  ) {
    this.id = id;
    this.ownerId = ownerId;
    this.ownerFactions = ownerFactions;
    this.mapId = mapId;
    this.spriteId = spriteId;
    this.facing = facing;
    this.renderWidth = renderWidth;
    this.renderHeight = renderHeight;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.velocityX = velocityX;
    this.velocityY = velocityY;
    this.damage = damage;
    this.expiresAtMs = expiresAtMs;
    this.damageType = damageType;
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

  @Override
  public void moveTo(String mapId, float x, float y) {
    this.mapId = mapId;
    this.x = x;
    this.y = y;
  }
}
