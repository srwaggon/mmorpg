package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.simulation.combat.DamageType;
import jakarta.annotation.Nullable;

public record AmmunitionProfile(
    @Nullable AmmunitionType ammunitionType,
    int bonusDamage,
    @Nullable DamageType damageTypeOverride,
    @Nullable String spriteIdOverride,
    float speedMultiplier
) {
  public AmmunitionProfile {
    if (speedMultiplier <= 0f) {
      speedMultiplier = 1.0f;
    }
  }
}
