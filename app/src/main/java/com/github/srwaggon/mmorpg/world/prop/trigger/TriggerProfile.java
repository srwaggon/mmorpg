package com.github.srwaggon.mmorpg.world.prop.trigger;

import org.jspecify.annotations.Nullable;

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
    @Nullable String triggerMessage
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
}
