package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;

public class DamageMitigationResolver {

  private static final float RESISTANCE_SCALE = 100f;
  private static final int MINIMUM_DAMAGE_FLOOR = 1;

  public int mitigate(Actor target, int rawDamage, DamageType damageType) {
    if (rawDamage <= 0) {
      return 0;
    }

    int afterDeflection = Math.max(0, rawDamage - totalDeflection(target, damageType));

    int totalRating = totalResistanceRating(target, damageType);
    float afterResistance = afterDeflection * calculateMultiplier(totalRating);

    int finalDamage = Math.round(afterResistance) - totalReduction(target, damageType);
    return Math.max(MINIMUM_DAMAGE_FLOOR, finalDamage);
  }

  public int totalDeflection(Actor target, DamageType damageType) {
    int innateDeflection = target.baseDeflectionFor(damageType);
    int equipmentDeflection = target.getEquipment().totalDeflection(damageType);
    // Future hooks: active blocking/parry stance, heavy armor deflection bonuses, active buffs
    return innateDeflection + equipmentDeflection;
  }

  public int totalResistanceRating(Actor target, DamageType damageType) {
    int innateResistance = target.baseResistanceFor(damageType);
    int equipmentResistance = target.getEquipment().totalResistance(damageType);
    // Future hooks: skill levels (light/heavy armor, poise), raw attributes, active buffs/debuffs
    return innateResistance + equipmentResistance;
  }

  public int totalReduction(Actor target, DamageType damageType) {
    int innateReduction = target.baseReductionFor(damageType);
    int equipmentReduction = target.getEquipment().totalReduction(damageType);
    // Future hooks: rare mastery milestones, stoneskin/ward consumables, active buffs
    return innateReduction + equipmentReduction;
  }

  private float calculateMultiplier(int totalRating) {
    if (totalRating >= 0) {
      return RESISTANCE_SCALE / (RESISTANCE_SCALE + totalRating);
    }
    return 1f + (Math.abs(totalRating) / RESISTANCE_SCALE);
  }
}
