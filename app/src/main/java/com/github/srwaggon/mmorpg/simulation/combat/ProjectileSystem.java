package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.effect.EffectApplier;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Collision;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProjectileSystem {

  private static final float MAX_STEP_PIXELS = 8f;

  private final TargetingPolicy targetingPolicy;
  private final CombatHit combatHit;
  private final EffectApplier effectApplier;

  public ProjectileSystem(
      TargetingPolicy targetingPolicy,
      CombatHit combatHit,
      EffectApplier effectApplier
  ) {
    this.targetingPolicy = targetingPolicy;
    this.combatHit = combatHit;
    this.effectApplier = effectApplier;
  }

  public void update(GameState gameState, float deltaSeconds, long nowMs) {
    List<String> expiredOrConsumedIds = new ArrayList<>();

    for (Projectile projectile : gameState.projectiles()) {
      if (projectile.isExpired(nowMs)) {
        if (projectile.triggerEffectsOnExpire) {
          triggerLocationEffects(gameState, projectile, nowMs);
        }
        expiredOrConsumedIds.add(projectile.id);
        continue;
      }

      if (advanceAndCheckImpact(gameState, projectile, deltaSeconds, nowMs)) {
        expiredOrConsumedIds.add(projectile.id);
      }
    }

    expiredOrConsumedIds.forEach(gameState::removeProjectile);
  }


  private boolean advanceAndCheckImpact(
      GameState gameState,
      Projectile projectile,
      float deltaSeconds,
      long nowMs
  ) {
    float totalDeltaX = projectile.velocityX * deltaSeconds;
    float totalDeltaY = projectile.velocityY * deltaSeconds;
    float maxDelta = Math.max(Math.abs(totalDeltaX), Math.abs(totalDeltaY));

    int stepCount = Math.max(1, (int) Math.ceil(maxDelta / MAX_STEP_PIXELS));
    float stepX = totalDeltaX / stepCount;
    float stepY = totalDeltaY / stepCount;

    for (int step = 0; step < stepCount; step++) {
      projectile.x += stepX;
      projectile.y += stepY;

      if (hitWallOrMapEdge(gameState, projectile)) {
        if (projectile.triggerEffectsOnWallHit) {
          triggerLocationEffects(gameState, projectile, nowMs);
        }
        return true;
      }

      Optional<Actor> struckTarget = findStruckTarget(gameState, projectile);
      if (struckTarget.isPresent()) {
        Actor target = struckTarget.get();
        Actor attacker = gameState.findActor(projectile.ownerId).orElse(null);
        if (attacker != null) {
          attacker.setTargetActorId(target.id);
        }
        if (projectile.damage > 0) {
          combatHit.apply(gameState, attacker, target, projectile.facing, projectile.damage, projectile.damageType, nowMs);
        }
        if (!projectile.onHitEffects.isEmpty()) {
          effectApplier.applyAtLocation(gameState, attacker, projectile, projectile.onHitEffects, nowMs);
          effectApplier.applyAll(gameState, attacker, projectile, projectile.facing, target, projectile.onHitEffects, nowMs);
        }
        return true;
      }

    }

    return false;
  }

  private boolean hitWallOrMapEdge(GameState gameState, Projectile projectile) {
    Optional<TileMap> map = gameState.getMap(projectile.mapId);
    if (map.isEmpty()) {
      return true;
    }
    TileMap tileMap = map.get();
    if (Collision.collidesWithTile(tileMap, projectile, Tile::blocksFlying)) {
      return true;
    }
    if (projectile.centerX() < 0f) {
      return tileMap.neighbor(CardinalDirection.LEFT).isEmpty();
    }
    if (projectile.centerX() > tileMap.widthPixels()) {
      return tileMap.neighbor(CardinalDirection.RIGHT).isEmpty();
    }
    if (projectile.centerY() < 0f) {
      return tileMap.neighbor(CardinalDirection.UP).isEmpty();
    }
    if (projectile.centerY() > tileMap.heightPixels()) {
      return tileMap.neighbor(CardinalDirection.DOWN).isEmpty();
    }

    return false;
  }

  private Optional<Actor> findStruckTarget(GameState gameState, Projectile projectile) {
    return Collision.findOverlappingActors(gameState, projectile).stream()
        .filter(candidate -> targetingPolicy.isAllowedToHurt(
            projectile.ownerId,
            projectile.ownerFactions,
            projectile.mapId,
            candidate
        ))
        .findFirst();
  }

  private void triggerLocationEffects(GameState gameState, Projectile projectile, long nowMs) {
    if (projectile.onHitEffects.isEmpty()) {
      return;
    }
    Actor owner = gameState.findActor(projectile.ownerId).orElse(null);
    effectApplier.applyAtLocation(gameState, owner, projectile, projectile.onHitEffects, nowMs);
  }

}
