package com.github.srwaggon.mmorpg.prop.trigger;

import com.github.srwaggon.mmorpg.effect.Effect;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public record TriggerProfile(
    TriggerMode mode,
    TargetFilter targetFilter,
    boolean ignoreOwner,
    float radiusPixels,
    long armingDelayMs,
    long pulseIntervalMs,
    int maxTriggers,
    boolean despawnWhenDepleted,
    int damageAmount,
    int healAmount,
    @Nullable String triggerMessage,
    @Nullable List<Effect> effects
) {

  public enum TriggerMode {
    ON_STEP,
    PERIODIC_PULSE
  }

  public enum TargetFilter {
    ANY_ACTOR,
    HOSTILES_ONLY,
    ALLIES_ONLY
  }

  public TriggerProfile {
    mode = mode != null ? mode : TriggerMode.ON_STEP;
    targetFilter = targetFilter != null ? targetFilter : TargetFilter.ANY_ACTOR;
    effects = effects == null ? List.of() : List.copyOf(effects);
    if (radiusPixels < 0) {
      throw new IllegalArgumentException("radiusPixels must not be negative");
    }
    if (armingDelayMs < 0 || pulseIntervalMs < 0) {
      throw new IllegalArgumentException("armingDelayMs and pulseIntervalMs must not be negative");
    }
    if (maxTriggers < 0) {
      throw new IllegalArgumentException("maxTriggers must not be negative (0 = unlimited)");
    }
  }

  public List<Effect> resolvedEffects() {
    if (!effects.isEmpty()) {
      return effects;
    }
    List<Effect> legacyEffects = new ArrayList<>();
    if (damageAmount > 0) {
      legacyEffects.add(new Effect.InstantDamage(damageAmount, DamageType.PHYSICAL, false));
    }
    if (healAmount > 0) {
      legacyEffects.add(new Effect.InstantHeal(healAmount));
    }
    return List.copyOf(legacyEffects);
  }
}
