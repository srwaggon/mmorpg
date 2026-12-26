package com.github.srwaggon.mmorpg.actor.controller;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.combat.AttackRangeResolver;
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
  private final float wanderRange = 140f;
  private final float aggroRange = 180f;
  private final float leashRange = 260f;

  private final AttackRangeResolver attackRangeResolver;
  private final TargetingPolicy targetingPolicy;
  private final MeleeResolver meleeResolver;

  public long nextWanderMs = 0L;

  public ActorAiController(
      AttackRangeResolver attackRangeResolver,
      TargetingPolicy targetingPolicy,
      MeleeResolver meleeResolver
  ) {
    this.attackRangeResolver = attackRangeResolver;
    this.targetingPolicy = targetingPolicy;
    this.meleeResolver = meleeResolver;
  }

  @Override
  public void update(GameState gameState, Actor actor, long nowMs) {
    if (!actor.isAlive()) {
      return;
    }
    float distFromSpawn = Distance.between(actor.x, actor.y, actor.spawnX, actor.spawnY);
    Optional<Actor> target = findNearestTarget(gameState, actor);

    if (target.isPresent() && distFromSpawn < leashRange) {
      engageTarget(gameState, actor, target.get(), nowMs);
    } else if (distFromSpawn > wanderRange) {
      steerToward(actor, actor.spawnX, actor.spawnY, 0.5f);
    } else if (nowMs >= nextWanderMs) {
      pickRandomWander(actor, nowMs);
    }
  }

  public void engageTarget(GameState gameState, Actor actor, Actor target, long nowMs) {
    float dx = target.centerX() - actor.centerX();
    float dy = target.centerY() - actor.centerY();

    float distance = Distance.between(dx, dy);
    float attackRange = attackRangeResolver.effectiveMeleeRange(actor);

    if (distance <= attackRange) {
      actor.velocityX = 0;
      actor.velocityY = 0;
      actor.facing = CardinalDirection.fromVector(dx, dy, actor.facing);
      meleeResolver.meleeAttack(gameState, actor, actor.facing, nowMs);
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
    float dx = destinationX - actor.x;
    float dy = destinationY - actor.y;
    float distance = Distance.between(dx, dy);
    actor.velocityX = (dx / distance) * speedFactor;
    actor.velocityY = (dy / distance) * speedFactor;
    actor.facing = CardinalDirection.fromVector(actor.velocityX, actor.velocityY, actor.facing);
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
