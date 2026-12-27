package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import java.util.Map;

public record ArmorProfile(
    Map<DamageType, Integer> deflections,
    Map<DamageType, Integer> resistances,
    Map<DamageType, Integer> reductions,
    String broadSkillId,
    String specificSkillId,
    int defaultDurability
) {
  public ArmorProfile {
    deflections = deflections == null ? Map.of() : Map.copyOf(deflections);
    resistances = resistances == null ? Map.of() : Map.copyOf(resistances);
    reductions = reductions == null ? Map.of() : Map.copyOf(reductions);
  }

  public int deflectionFor(DamageType damageType) {
    if (damageType == null) {
      return 0;
    }
    return deflections.getOrDefault(damageType, 0);
  }

  public int resistanceFor(DamageType damageType) {
    if (damageType == null) {
      return 0;
    }
    return resistances.getOrDefault(damageType, 0);
  }

  public int reductionFor(DamageType damageType) {
    if (damageType == null) {
      return 0;
    }
    return reductions.getOrDefault(damageType, 0);
  }
}
