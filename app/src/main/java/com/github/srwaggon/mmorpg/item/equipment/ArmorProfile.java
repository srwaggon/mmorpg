package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import java.util.Map;

public record ArmorProfile(
    Map<DamageType, Integer> resistances,
    String broadSkillId,
    String specificSkillId,
    int defaultDurability
) {
  public ArmorProfile {
    resistances = resistances == null ? Map.of() : Map.copyOf(resistances);
  }

  public int resistanceFor(DamageType damageType) {
    if (damageType == null) {
      return 0;
    }
    return resistances.getOrDefault(damageType, 0);
  }
}
