package com.github.srwaggon.mmorpg.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.DamageType;
import com.github.srwaggon.mmorpg.item.WeaponProfile;

public class AttackDamageTypeResolver {

  public DamageType effectiveDamageType(Actor actor) {
    return actor.equipment.equippedWeapon()
        .map(WeaponProfile::damageType)
        .orElse(DamageType.PHYSICAL);
  }
}
