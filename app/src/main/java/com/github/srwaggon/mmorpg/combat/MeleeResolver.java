package com.github.srwaggon.mmorpg.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.DamageType;
import com.github.srwaggon.mmorpg.net.Packet.SlashEvent;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

public class MeleeResolver {

  private final TargetingPolicy targetingPolicy;
  private final AttackCooldownResolver attackCooldownResolver;
  private final AttackDamageTypeResolver attackDamageTypeResolver;
  private final AttackDamageResolver attackDamageResolver;
  private final AttackRangeResolver attackRangeResolver;

  public MeleeResolver(
      TargetingPolicy targetingPolicy,
      AttackCooldownResolver attackCooldownResolver,
      AttackDamageTypeResolver attackDamageTypeResolver,
      AttackDamageResolver attackDamageResolver,
      AttackRangeResolver attackRangeResolver
  ) {
    this.targetingPolicy = targetingPolicy;
    this.attackCooldownResolver = attackCooldownResolver;
    this.attackDamageTypeResolver = attackDamageTypeResolver;
    this.attackDamageResolver = attackDamageResolver;
    this.attackRangeResolver = attackRangeResolver;
  }

  private static final float SLASH_HALF_ARC = (float) Math.toRadians(55);

  public void meleeAttack(GameState gameState, Actor attacker, CardinalDirection direction, long nowMs) {
    if (!attacker.isAlive()) {
      return;
    }
    float cooldownMs = attackCooldownResolver.effectiveAttackCooldownMs(attacker);
    if (nowMs - attacker.lastAttackTimeMs < cooldownMs) {
      return;
    }
    attacker.lastAttackTimeMs = nowMs;
    float attackRangeMelee = attackRangeResolver.effectiveMeleeRange(attacker);
    DamageType damageType = attackDamageTypeResolver.effectiveDamageType(attacker);
    int damage = attackDamageResolver.effectiveMeleeDamage(attacker);

    gameState.emit(new SlashEvent(
        attacker.id,
        attacker.mapId,
        attacker.centerX(),
        attacker.centerY(),
        direction.angleRadians,
        attackRangeMelee
    ));

    for (Actor target : gameState.actors()) {
      if (!attacker.onSameMapAs(target)) {
        continue;
      }
      if (target == attacker || !target.isAlive()) {
        continue;
      }
      if (!targetingPolicy.isAllowedToHurt(attacker, target)) {
        continue;
      }
      if (isHit(attacker, direction, target, attackRangeMelee)) {
        attacker.targetActorId = target.id;
        CombatHit.apply(gameState, target, direction, damage, damageType, nowMs);
      }
    }
  }

  private boolean isHit(Actor attacker, CardinalDirection direction, Actor target, float attackRangeMelee) {
    return ConeGeometry.isWithinCone(
        attacker.centerX(),
        attacker.centerY(),
        direction.angleRadians,
        target.centerX(),
        target.centerY(),
        attackRangeMelee,
        SLASH_HALF_ARC
    );
  }

}
