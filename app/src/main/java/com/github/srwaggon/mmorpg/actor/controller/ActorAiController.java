package com.github.srwaggon.mmorpg.actor.controller;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.TargetingPolicy;
import com.github.srwaggon.mmorpg.utility.Distance;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

import org.jspecify.annotations.NonNull;

import java.util.Comparator;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class ActorAiController implements ActorController {

  public static final float MOVEMENT_SPEED = 0.55f;
  private static final float SPAWN_RETURN_TOLERANCE = 4f;
  private final float wanderRange = 140f;
  private final float aggroRange = 180f;
  private final float leashRange = 260f;

  private final TargetingPolicy targetingPolicy;
  private final MeleeResolver meleeResolver;

  public long nextWanderMs = 0L;
  private boolean returningToSpawn = false;

  public ActorAiController(
      TargetingPolicy targetingPolicy,
      MeleeResolver meleeResolver
  ) {
    this.targetingPolicy = targetingPolicy;
    this.meleeResolver = meleeResolver;
  }

  @Override
  public void update(GameState gameState, Actor actor, long nowMs) {
    if (!actor.isAlive()) {
      return;
    }
    float distFromSpawn = Distance.between(actor.centerX(), actor.centerY(), actor.spawnX, actor.spawnY);

    if (distFromSpawn >= leashRange) {
      returningToSpawn = true;
      actor.clearTarget();
    }

    if (returningToSpawn) {
      if (distFromSpawn <= SPAWN_RETURN_TOLERANCE) {
        returningToSpawn = false;
        actor.velocityX = 0f;
        actor.velocityY = 0f;
      } else {
        steerToward(actor, actor.spawnX, actor.spawnY, MOVEMENT_SPEED);
        return;
      }
    }

    Optional<Actor> target = resolveTarget(gameState, actor);

    if (target.isPresent()) {
      Actor activeTarget = target.get();
      actor.setTargetActorId(activeTarget.id);
      engageTarget(gameState, actor, activeTarget, nowMs);
    } else {
      actor.clearTarget();
      if (distFromSpawn > wanderRange) {
        steerToward(actor, actor.spawnX, actor.spawnY, 0.5f);
      } else if (nowMs >= nextWanderMs) {
        pickRandomWander(actor, nowMs);
      }
    }
  }

  private Optional<Actor> resolveTarget(GameState gameState, Actor actor) {
    Optional<Actor> existingThreatTarget = actor.threatTable.resolveHighestThreatTarget(
        gameState,
        actor,
        targetingPolicy
    );
    if (existingThreatTarget.isPresent()) {
      return existingThreatTarget;
    }

    Optional<Actor> nearbyTarget = findNearestTarget(gameState, actor);
    nearbyTarget.ifPresent(candidate -> actor.threatTable.recordThreat(candidate.id, 1));
    return nearbyTarget;
  }

  public void engageTarget(GameState gameState, Actor actor, Actor target, long nowMs) {
    float dx = target.centerX() - actor.centerX();
    float dy = target.centerY() - actor.centerY();
    CardinalDirection desiredFacing = CardinalDirection.fromVector(dx, dy, actor.facing);

    if (meleeResolver.canHit(actor, desiredFacing, target)) {
      actor.velocityX = 0;
      actor.velocityY = 0;
      actor.facing = desiredFacing;
      meleeResolver.resolve(gameState, actor, desiredFacing, nowMs);
    } else {
      steerToward(actor, target.centerX(), target.centerY(), MOVEMENT_SPEED);
    }
  }

  public void pickRandomWander(Actor actor, long nowMs) {
    var rng = ThreadLocalRandom.current();
    double angle = rng.nextDouble(Math.PI * 2);
    actor.velocityX = (float) Math.cos(angle) * 0.4f;
    actor.velocityY = (float) Math.sin(angle) * 0.4f;
    actor.facing = CardinalDirection.fromVector(actor.velocityX, actor.velocityY, actor.facing);
    nextWanderMs = nowMs + rng.nextLong(1000, 3000);
  }

  public static void steerToward(Actor actor, float destinationX, float destinationY, float speedFactor) {
    float dx = destinationX - actor.centerX();
    float dy = destinationY - actor.centerY();
    float distance = Distance.between(dx, dy);
    if (distance > 0f) {
      actor.velocityX = (dx / distance) * speedFactor;
      actor.velocityY = (dy / distance) * speedFactor;
      actor.facing = CardinalDirection.fromVector(actor.velocityX, actor.velocityY, actor.facing);
    }
  }

  private Optional<Actor> findNearestTarget(GameState gameState, Actor actor) {
    return gameState.actors().stream()
        .filter(other -> targetingPolicy.isAllowedToHurt(actor, other))
        .filter(candidate -> withinAggroRange(actor, candidate))
        .min(distance(actor));
  }

  private static @NonNull Comparator<Actor> distance(Actor actor) {
    return Comparator.comparingDouble(actor::distance);
  }

  private boolean withinAggroRange(Actor actor, Actor target) {
    return actor.distance(target) <= aggroRange;
  }
}
