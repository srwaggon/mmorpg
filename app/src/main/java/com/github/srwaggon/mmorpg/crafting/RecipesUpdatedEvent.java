package com.github.srwaggon.mmorpg.crafting;

import java.util.List;

public record RecipesUpdatedEvent(
    List<RecipeDefinition> recipes
) {
  public RecipesUpdatedEvent {
    recipes = recipes == null ? List.of() : List.copyOf(recipes);
  }
}
