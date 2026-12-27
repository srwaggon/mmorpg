package com.github.srwaggon.mmorpg.item.loot;

public record LootDropEntry(
    String itemId,
    double dropChance,
    int minimumQuantity,
    int maximumQuantity
) {
  public LootDropEntry {
    if (dropChance < 0.0 || dropChance > 1.0) {
      throw new IllegalArgumentException("dropChance must be between 0.0 and 1.0");
    }
    if (minimumQuantity < 0 || maximumQuantity < minimumQuantity) {
      throw new IllegalArgumentException("Invalid quantity range: " + minimumQuantity + ".." + maximumQuantity);
    }
  }
}
