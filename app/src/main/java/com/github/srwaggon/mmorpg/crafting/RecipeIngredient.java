package com.github.srwaggon.mmorpg.crafting;

import java.util.Objects;

public record RecipeIngredient(
    String itemId,
    int quantity
) {
  public RecipeIngredient {
    Objects.requireNonNull(itemId, "itemId must not be null");
    if (itemId.isBlank()) {
      throw new IllegalArgumentException("itemId must not be blank");
    }
    if (quantity < 1) {
      throw new IllegalArgumentException("quantity must be >= 1");
    }
  }
}
