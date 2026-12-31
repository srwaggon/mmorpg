package com.github.srwaggon.mmorpg.world.prop.shrine;

import org.jspecify.annotations.Nullable;

public record ShrineProfile(
    int healAmount,
    long cooldownMs,
    @Nullable String cooldownSpriteId,
    @Nullable String activationMessage
) {
  public ShrineProfile {
    if (cooldownMs < 0) {
      throw new IllegalArgumentException("cooldownMs must not be negative");
    }
  }

  public boolean healsToFull() {
    return healAmount <= 0;
  }
}
