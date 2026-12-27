package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;

public class AttackDamageResolver {

  public int effectiveAttackDamage(Actor actor) {
    return actor.getEquipment().equippedWeapon()
        .map(WeaponProfile::baseDamage)
        .orElse(actor.attackDamageMelee);
  }
}
