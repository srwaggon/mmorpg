package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.effect.Effect;
import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SizedMovable;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.entity.Expiring;
import com.github.srwaggon.mmorpg.world.entity.Identifiable;
import com.github.srwaggon.mmorpg.world.entity.Owned;
import com.github.srwaggon.mmorpg.world.entity.WorldEntity;

import java.util.List;
import java.util.Optional;

public class Projectile implements Identifiable<String>, WorldEntity, SizedMovable, Expiring, Owned {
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
  public final List<Effect> onHitEffects;
  public final boolean triggerEffectsOnWallHit;
  public final boolean triggerEffectsOnExpire;

  public Projectile(
      String id,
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
    this(
        id, ownerId, ownerFactions, mapId, spriteId, facing,
        renderWidth, renderHeight, x, y, width, height,
        velocityX, velocityY, damage, damageType, expiresAtMs,
        List.of(), false, false
    );
  }

  public Projectile(
      String id,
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
      long expiresAtMs,
      List<Effect> onHitEffects,
      boolean triggerEffectsOnWallHit,
      boolean triggerEffectsOnExpire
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
    this.damageType = damageType;
    this.expiresAtMs = expiresAtMs;
    this.onHitEffects = onHitEffects == null ? List.of() : List.copyOf(onHitEffects);
    this.triggerEffectsOnWallHit = triggerEffectsOnWallHit;
    this.triggerEffectsOnExpire = triggerEffectsOnExpire;
  }


  @Override
  public String id() {
    return id;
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

  @Override
  public boolean isExpired(long nowMs) {
    return nowMs >= expiresAtMs;
  }

  @Override
  public Optional<String> ownerId() {
    return Optional.empty();
  }
}
