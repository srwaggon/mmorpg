package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;

public class AttackRangeResolver {

  public float effectiveMeleeRange(Actor actor) {
    return actor.getEquipment().equippedWeapon()
        .map(weapon -> (float) weapon.range())
        .orElse(actor.attackRangeMelee);
  }
}
