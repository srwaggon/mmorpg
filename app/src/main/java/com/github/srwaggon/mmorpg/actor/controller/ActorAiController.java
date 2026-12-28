package com.github.srwaggon.mmorpg.actor.controller;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.equipment.AmmunitionType;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.equipment.ProjectileProfile;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;
import com.github.srwaggon.mmorpg.simulation.combat.AttackCooldownResolver;
import com.github.srwaggon.mmorpg.simulation.combat.AttackRangeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.RangedAttackResolver;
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
  private static final float RANGED_LANE_TOLERANCE = 10f;
  private static final float RANGED_KITE_DISTANCE = 64f;
  private static final float RANGED_PREFERRED_RANGE_RATIO = 0.85f;
  private static final long POST_ATTACK_UNSHIELDED_MS = 200L;

  private final float wanderRange = 140f;
  private final float aggroRange = 180f;
  private final float leashRange = 260f;

  private final TargetingPolicy targetingPolicy;
  private final MeleeResolver meleeResolver;
  private final RangedAttackResolver rangedAttackResolver;
  private final AttackRangeResolver attackRangeResolver;
  private final AttackCooldownResolver attackCooldownResolver;

  public long nextWanderMs = 0L;
  private boolean returningToSpawn = false;

  public ActorAiController(
      TargetingPolicy targetingPolicy,
      MeleeResolver meleeResolver,
      RangedAttackResolver rangedAttackResolver,
      AttackRangeResolver attackRangeResolver,
      AttackCooldownResolver attackCooldownResolver
  ) {
    this.targetingPolicy = targetingPolicy;
    this.meleeResolver = meleeResolver;
    this.rangedAttackResolver = rangedAttackResolver;
    this.attackRangeResolver = attackRangeResolver;
    this.attackCooldownResolver = attackCooldownResolver;
  }

  @Override
  public void update(GameState gameState, Actor actor, long nowMs) {
    if (!actor.isAlive()) {
      return;
    }
    float distFromSpawn = Distance.between(actor.x, actor.y, actor.spawnX, actor.spawnY);

    if (distFromSpawn >= leashRange) {
      returningToSpawn = true;
      actor.clearTarget();
    }

    if (returningToSpawn) {
      actor.lowerShield(nowMs, Actor.BLOCK_RECOVERY_MS);
      if (distFromSpawn <= SPAWN_RETURN_TOLERANCE) {
        returningToSpawn = false;
        actor.velocityX = 0f;
        actor.velocityY = 0f;
      } else {
        steerToward(actor, actor.spawnX + (actor.width / 2f), actor.spawnY + (actor.height / 2f), MOVEMENT_SPEED);
        return;
      }
    }

    Optional<Actor> target = resolveTarget(gameState, actor);

    if (target.isPresent()) {
      Actor activeTarget = target.get();
      actor.setTargetActorId(activeTarget.id);
      engageTarget(gameState, actor, activeTarget, nowMs);
    } else {
      actor.lowerShield(nowMs, Actor.BLOCK_RECOVERY_MS);
      actor.clearTarget();
      if (distFromSpawn > wanderRange) {
        steerToward(actor, actor.spawnX + (actor.width / 2f), actor.spawnY + (actor.height / 2f), 0.5f);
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
    Optional<WeaponProfile> rangedWeapon = actor.getEquipment().equippedWeapon()
        .filter(WeaponProfile::isRanged)
        .filter(weapon -> hasUsableAmmunition(actor, weapon));

    if (rangedWeapon.isPresent()) {
      engageRanged(gameState, actor, target, nowMs);
    } else {
      engageMelee(gameState, actor, target, nowMs);
    }
  }

  private void engageMelee(GameState gameState, Actor actor, Actor target, long nowMs) {
    float dx = target.centerX() - actor.centerX();
    float dy = target.centerY() - actor.centerY();
    CardinalDirection desiredFacing = CardinalDirection.fromVector(dx, dy, actor.facing);
    boolean inMeleeRange = meleeResolver.canHit(actor, desiredFacing, target);
    boolean attackReady = isAttackReady(actor, nowMs);

    if (inMeleeRange && attackReady) {
      actor.lowerShield(nowMs, Actor.BLOCK_RECOVERY_MS);
      actor.velocityX = 0f;
      actor.velocityY = 0f;
      actor.facing = desiredFacing;
      meleeResolver.resolve(gameState, actor, desiredFacing, nowMs);
      return;
    }

    if (shouldRaiseShield(actor, nowMs)) {
      actor.raiseShield(nowMs);
    }

    if (inMeleeRange) {
      actor.velocityX = 0f;
      actor.velocityY = 0f;
      actor.facing = desiredFacing;
    } else {
      steerToward(actor, target.centerX(), target.centerY(), MOVEMENT_SPEED);
      actor.facing = desiredFacing;
    }
  }

  private void engageRanged(GameState gameState, Actor actor, Actor target, long nowMs) {
    float dx = target.centerX() - actor.centerX();
    float dy = target.centerY() - actor.centerY();
    float distance = Distance.between(dx, dy);
    float maxRange = attackRangeResolver.effectiveAttackRange(actor);
    float preferredRange = maxRange * RANGED_PREFERRED_RANGE_RATIO;
    CardinalDirection towardTarget = CardinalDirection.fromVector(dx, dy, actor.facing);
    boolean aligned = isAlignedCardinally(dx, dy);
    boolean attackReady = isAttackReady(actor, nowMs);

    // 1. Kite away if target gets too close (while staying within leash range)
    float distFromSpawn = Distance.between(actor.x, actor.y, actor.spawnX, actor.spawnY);
    if (distance < RANGED_KITE_DISTANCE && distFromSpawn < leashRange * 0.85f) {
      float awayX = actor.centerX() - dx;
      float awayY = actor.centerY() - dy;
      steerToward(actor, awayX, awayY, MOVEMENT_SPEED);
      actor.facing = towardTarget;
      if (aligned && attackReady) {
        actor.lowerShield(nowMs, Actor.BLOCK_RECOVERY_MS);
        rangedAttackResolver.resolve(gameState, actor, towardTarget, nowMs);
      } else if (shouldRaiseShield(actor, nowMs)) {
        actor.raiseShield(nowMs);
      }
      return;
    }

    // 2. Close distance if outside comfortable firing range
    if (distance > preferredRange) {
      if (shouldRaiseShield(actor, nowMs)) {
        actor.raiseShield(nowMs);
      }
      steerToward(actor, target.centerX(), target.centerY(), MOVEMENT_SPEED);
      actor.facing = towardTarget;
      return;
    }

    // 3. Strafe into a cardinal firing lane if diagonal to target
    if (!aligned) {
      if (shouldRaiseShield(actor, nowMs)) {
        actor.raiseShield(nowMs);
      }
      if (Math.abs(dx) < Math.abs(dy)) {
        steerToward(actor, target.centerX(), actor.centerY(), MOVEMENT_SPEED);
      } else {
        steerToward(actor, actor.centerX(), target.centerY(), MOVEMENT_SPEED);
      }
      actor.facing = towardTarget;
      return;
    }

    // 4. In range and aligned: hold position and fire when ready, guard between shots
    actor.velocityX = 0f;
    actor.velocityY = 0f;
    actor.facing = towardTarget;
    if (attackReady) {
      actor.lowerShield(nowMs, Actor.BLOCK_RECOVERY_MS);
      rangedAttackResolver.resolve(gameState, actor, towardTarget, nowMs);
    } else if (shouldRaiseShield(actor, nowMs)) {
      actor.raiseShield(nowMs);
    }
  }

  private boolean isAttackReady(Actor actor, long nowMs) {
    float cooldownMs = attackCooldownResolver.effectiveAttackCooldownMs(actor);
    return (nowMs - actor.lastAttackTimeMs) >= cooldownMs;
  }

  private boolean shouldRaiseShield(Actor actor, long nowMs) {
    return actor.canBlock(nowMs)
        && (nowMs - actor.lastAttackTimeMs) >= POST_ATTACK_UNSHIELDED_MS;
  }

  private boolean isAlignedCardinally(float dx, float dy) {
    return Math.abs(dx) <= RANGED_LANE_TOLERANCE || Math.abs(dy) <= RANGED_LANE_TOLERANCE;
  }

  private boolean hasUsableAmmunition(Actor actor, WeaponProfile weapon) {
    ProjectileProfile projectileProfile = weapon.projectileProfile();
    if (projectileProfile == null) {
      return false;
    }
    AmmunitionType requiredType = projectileProfile.requiredAmmunitionType();
    if (requiredType == null) {
      return true;
    }

    return actor.getEquipment().itemInSlot(EquipmentSlot.AMMUNITION)
        .filter(stack -> stack.quantity() > 0)
        .map(stack -> stack.item().ammunitionProfile())
        .map(ammo -> ammo.ammunitionType() == requiredType)
        .orElse(false);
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

  private Optional findNearestTarget(GameState gameState, Actor actor) {
    return gameState.actors().stream()
        .filter(other -> targetingPolicy.isAllowedToHurt(actor, other))
        .filter(candidate -> withinAggroRange(actor, candidate))
        .min(distance(actor));
  }

  private static @NonNull Comparator distance(Actor actor) {
    return Comparator.comparingDouble(actor::distance);
  }

  private boolean withinAggroRange(Actor actor, Actor target) {
    return actor.distance(target) <= aggroRange;
  }
}
