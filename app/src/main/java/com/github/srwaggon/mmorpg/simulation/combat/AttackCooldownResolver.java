package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;

public class AttackCooldownResolver {

  public float effectiveAttackCooldownMs(Actor actor) {
    return actor.getEquipment().equippedWeapon()
        .map(weapon -> (float) weapon.cooldownMilliseconds())
        .orElse(actor.attackCooldownMs) * actor.activeEffects().attackCooldownMultiplier();
  }
}
