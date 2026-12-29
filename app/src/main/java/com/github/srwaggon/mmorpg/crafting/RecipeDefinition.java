package com.github.srwaggon.mmorpg.crafting;

import com.fasterxml.jackson.annotation.JsonIgnore;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public record RecipeDefinition(
    String id,
    String displayName,
    @Nullable String requiredStationType,
    int requiredStationTier,
    List<RecipeIngredient> ingredients,
    String outputItemId,
    int outputQuantity
) {
  public RecipeDefinition {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(displayName, "displayName must not be null");
    Objects.requireNonNull(outputItemId, "outputItemId must not be null");
    if (id.isBlank() || displayName.isBlank() || outputItemId.isBlank()) {
      throw new IllegalArgumentException("Recipe id, displayName, and outputItemId must not be blank");
    }
    requiredStationType = (requiredStationType == null || requiredStationType.isBlank())
        ? null
        : requiredStationType.trim().toLowerCase();
    requiredStationTier = Math.max(0, requiredStationTier);
    ingredients = ingredients == null ? List.of() : List.copyOf(ingredients);
    if (ingredients.isEmpty()) {
      throw new IllegalArgumentException("Recipe must have at least one ingredient");
    }
    if (outputQuantity < 1) {
      throw new IllegalArgumentException("outputQuantity must be >= 1");
    }
  }

  @JsonIgnore
  public boolean isHandCraftable() {
    return requiredStationType == null;
  }
}
