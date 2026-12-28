package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.actor.controller.packet.AttackResolver;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;
import com.github.srwaggon.mmorpg.net.Packet.SlashEvent;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

public class MeleeResolver implements AttackResolver {

  private final TargetingPolicy targetingPolicy;
  private final AttackCooldownResolver attackCooldownResolver;
  private final AttackDamageTypeResolver attackDamageTypeResolver;
  private final AttackDamageResolver attackDamageResolver;
  private final AttackRangeResolver attackRangeResolver;
  private final CombatHit combatHit;

  public MeleeResolver(
      TargetingPolicy targetingPolicy,
      AttackCooldownResolver attackCooldownResolver,
      AttackDamageTypeResolver attackDamageTypeResolver,
      AttackDamageResolver attackDamageResolver,
      AttackRangeResolver attackRangeResolver,
      CombatHit combatHit
  ) {
    this.targetingPolicy = targetingPolicy;
    this.attackCooldownResolver = attackCooldownResolver;
    this.attackDamageTypeResolver = attackDamageTypeResolver;
    this.attackDamageResolver = attackDamageResolver;
    this.attackRangeResolver = attackRangeResolver;
    this.combatHit = combatHit;
  }

  private static final float SLASH_HALF_ARC = (float) Math.toRadians(55);

  @Override
  public void resolve(GameState gameState, Actor attacker, CardinalDirection direction, long nowMs) {
    if (!attacker.isAlive()) {
      return;
    }
    float cooldownMs = attackCooldownResolver.effectiveAttackCooldownMs(attacker);
    if (nowMs - attacker.lastAttackTimeMs < cooldownMs) {
      return;
    }
    attacker.lastAttackTimeMs = nowMs;
    float attackRangeMelee = attacker.getEquipment().equippedWeapon()
        .filter(WeaponProfile::isMelee)
        .map(weapon -> attackRangeResolver.effectiveAttackRange(attacker))
        .orElse(attacker.attackRangeMelee);
    DamageType damageType = attackDamageTypeResolver.effectiveDamageType(attacker);
    int damage = attackDamageResolver.effectiveAttackDamage(attacker);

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
        combatHit.apply(gameState, attacker, target, direction, damage, damageType, nowMs);
      }
    }
  }

  public boolean canHit(Actor attacker, CardinalDirection direction, Actor target) {
    float attackRangeMelee = attackRangeResolver.effectiveAttackRange(attacker);
    return isHit(attacker, direction, target, attackRangeMelee);
  }

  private boolean isHit(Actor attacker, CardinalDirection direction, Actor target, float attackRangeMelee) {
    return ConeGeometry.intersectsBox(
        attacker.centerX(),
        attacker.centerY(),
        direction.angleRadians,
        target.x(),
        target.y(),
        target.width(),
        target.height(),
        attackRangeMelee,
        SLASH_HALF_ARC
    );
  }

}
