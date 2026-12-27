package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;

public class DamageMitigationResolver {

  private static final float RESISTANCE_SCALE = 100f;
  private static final int MINIMUM_DAMAGE_FLOOR = 1;

  public int mitigate(Actor target, int rawDamage, DamageType damageType) {
    if (rawDamage <= 0) {
      return 0;
    }

    int totalRating = totalResistanceRating(target, damageType);
    float multiplier = calculateMultiplier(totalRating);
    int mitigatedDamage = Math.round(rawDamage * multiplier);
    return Math.max(MINIMUM_DAMAGE_FLOOR, mitigatedDamage);
  }

  public int totalResistanceRating(Actor target, DamageType damageType) {
    int innateResistance = target.baseResistanceFor(damageType);
    int equipmentResistance = target.getEquipment().totalResistance(damageType);
    // Future hooks: actor innate resistances, skill levels (light/heavy armor, poise), attributes, active effects
    return innateResistance + equipmentResistance;
  }

  private float calculateMultiplier(int totalRating) {
    if (totalRating >= 0) {
      return RESISTANCE_SCALE / (RESISTANCE_SCALE + totalRating);
    }
    return 1f + (Math.abs(totalRating) / RESISTANCE_SCALE);
  }
}
