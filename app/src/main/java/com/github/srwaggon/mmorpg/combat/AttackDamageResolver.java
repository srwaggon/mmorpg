package com.github.srwaggon.mmorpg.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.WeaponProfile;

public class AttackDamageResolver {

  public int effectiveMeleeDamage(Actor actor) {
    return actor.getEquipment().equippedWeapon()
        .map(WeaponProfile::baseDamage)
        .orElse(actor.attackDamageMelee);
  }
}
