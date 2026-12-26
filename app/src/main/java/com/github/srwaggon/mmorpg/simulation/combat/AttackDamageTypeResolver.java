package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;

public class AttackDamageTypeResolver {

  public DamageType effectiveDamageType(Actor actor) {
    return actor.equipment.equippedWeapon()
        .map(WeaponProfile::damageType)
        .orElse(DamageType.PHYSICAL);
  }
}
