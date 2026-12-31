package com.github.srwaggon.mmorpg.world.prop.station;

import java.util.Objects;

public record StationProfile(
    String stationType,
    int tier
) {
  public StationProfile {
    Objects.requireNonNull(stationType, "stationType must not be null");
    if (stationType.isBlank()) {
      throw new IllegalArgumentException("stationType must not be blank");
    }
    if (tier < 1) {
      tier = 1;
    }
  }
}
