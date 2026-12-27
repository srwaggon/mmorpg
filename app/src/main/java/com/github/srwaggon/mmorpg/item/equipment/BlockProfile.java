package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import java.util.Map;

public record BlockProfile(
    Map<DamageType, Integer> deflections,
    Map<DamageType, Integer> resistances,
    Map<DamageType, Integer> reductions,
    float parryDeflectionMultiplier,
    float moveSpeedMultiplier
) {
  public static final float DEFAULT_PARRY_MULTIPLIER = 2.0f;
  public static final float DEFAULT_MOVE_SPEED_MULTIPLIER = 0.6f;

  public BlockProfile {
    deflections = deflections == null ? Map.of() : Map.copyOf(deflections);
    resistances = resistances == null ? Map.of() : Map.copyOf(resistances);
    reductions = reductions == null ? Map.of() : Map.copyOf(reductions);
    if (parryDeflectionMultiplier <= 0f) {
      parryDeflectionMultiplier = DEFAULT_PARRY_MULTIPLIER;
    }
    if (moveSpeedMultiplier <= 0f) {
      moveSpeedMultiplier = DEFAULT_MOVE_SPEED_MULTIPLIER;
    }
  }

  public int deflectionFor(DamageType damageType) {
    return damageType == null ? 0 : deflections.getOrDefault(damageType, 0);
  }

  public int resistanceFor(DamageType damageType) {
    return damageType == null ? 0 : resistances.getOrDefault(damageType, 0);
  }

  public int reductionFor(DamageType damageType) {
    return damageType == null ? 0 : reductions.getOrDefault(damageType, 0);
  }
}
