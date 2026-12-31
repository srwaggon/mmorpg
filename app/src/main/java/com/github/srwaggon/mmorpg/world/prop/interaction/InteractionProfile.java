package com.github.srwaggon.mmorpg.world.prop.interaction;

import org.jspecify.annotations.Nullable;

public record InteractionProfile(
    InteractionRangeMode rangeMode,
    float extraReachMargin,
    float minRange,
    float maxRange,
    boolean requireFacing,
    @Nullable String promptLabel
) {
  public InteractionProfile {
    rangeMode = rangeMode != null ? rangeMode : InteractionRangeMode.ACTOR_REACH;
    if (minRange < 0f || maxRange < 0f) {
      throw new IllegalArgumentException("Interaction range bounds must be non-negative");
    }
    if (rangeMode == InteractionRangeMode.CUSTOM_RANGE && maxRange < minRange) {
      throw new IllegalArgumentException("maxRange must be >= minRange");
    }
  }

  public static InteractionProfile withinActorReach(boolean requireFacing, @Nullable String promptLabel) {
    return new InteractionProfile(InteractionRangeMode.ACTOR_REACH, 0f, 0f, 0f, requireFacing, promptLabel);
  }

  public static InteractionProfile unrestricted(@Nullable String promptLabel) {
    return new InteractionProfile(InteractionRangeMode.UNRESTRICTED, 0f, 0f, 0f, false, promptLabel);
  }
}
