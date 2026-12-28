package com.github.srwaggon.mmorpg.item.equipment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import org.jetbrains.annotations.Nullable;

public record WeaponProfile(
    DamageType damageType,
    int baseDamage,
    double range,
    long cooldownMilliseconds,
    String broadSkillId,
    String specificSkillId,
    int defaultDurability,
    @Nullable ProjectileProfile projectileProfile
) {
  @JsonIgnore
  public boolean isRanged() {
    return projectileProfile != null;
  }

  @JsonIgnore
  public boolean isMelee() {
    return projectileProfile == null;
  }
}
