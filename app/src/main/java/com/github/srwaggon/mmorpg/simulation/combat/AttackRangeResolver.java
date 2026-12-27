package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;

public class AttackRangeResolver {

  public float effectiveAttackRange(Actor actor) {
    return actor.getEquipment().equippedWeapon()
        .map(weapon -> (float) weapon.range())
        .orElse(actor.attackRangeMelee);
  }
}
