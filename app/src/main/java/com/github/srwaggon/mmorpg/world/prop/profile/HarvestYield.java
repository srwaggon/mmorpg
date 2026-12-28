package com.github.srwaggon.mmorpg.world.prop.profile;

import java.util.Objects;

public record HarvestYield(
    String itemId,
    int minQuantity,
    int maxQuantity,
    float dropChance
) {
  public HarvestYield {
    Objects.requireNonNull(itemId, "itemId must not be null");
    if (minQuantity < 1 || maxQuantity < minQuantity) {
      throw new IllegalArgumentException("Invalid yield quantity range");
    }
    if (dropChance <= 0f || dropChance > 1f) {
      throw new IllegalArgumentException("dropChance must be in (0, 1]");
    }
  }
}
