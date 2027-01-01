package com.github.srwaggon.mmorpg.effect;

import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import java.util.Map;

public record StatModifier(
    float moveSpeedMultiplier,
    float attackCooldownMultiplier,
    Map<DamageType, Integer> deflectionBonuses,
    Map<DamageType, Integer> resistanceBonuses,
    Map<DamageType, Integer> reductionBonuses
) {

  public static final StatModifier NONE = new StatModifier(1.0f, 1.0f, Map.of(), Map.of(), Map.of());

  public StatModifier {
    moveSpeedMultiplier = moveSpeedMultiplier > 0f ? moveSpeedMultiplier : 1.0f;
    attackCooldownMultiplier = attackCooldownMultiplier > 0f ? attackCooldownMultiplier : 1.0f;
    deflectionBonuses = deflectionBonuses == null ? Map.of() : Map.copyOf(deflectionBonuses);
    resistanceBonuses = resistanceBonuses == null ? Map.of() : Map.copyOf(resistanceBonuses);
    reductionBonuses = reductionBonuses == null ? Map.of() : Map.copyOf(reductionBonuses);
  }

  public int deflectionBonusFor(DamageType damageType, int stacks) {
    return deflectionBonuses.getOrDefault(damageType, 0) * Math.max(1, stacks);
  }

  public int resistanceBonusFor(DamageType damageType, int stacks) {
    return resistanceBonuses.getOrDefault(damageType, 0) * Math.max(1, stacks);
  }

  public int reductionBonusFor(DamageType damageType, int stacks) {
    return reductionBonuses.getOrDefault(damageType, 0) * Math.max(1, stacks);
  }
}
