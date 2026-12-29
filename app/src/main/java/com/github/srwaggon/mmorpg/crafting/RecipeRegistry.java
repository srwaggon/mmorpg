package com.github.srwaggon.mmorpg.crafting;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class RecipeRegistry {

  private final Map<String, RecipeDefinition> recipesById = new ConcurrentHashMap<>();

  public RecipeRegistry(Collection<RecipeDefinition> definitions) {
    if (definitions != null) {
      for (RecipeDefinition definition : definitions) {
        register(definition);
      }
    }
  }

  public void register(RecipeDefinition definition) {
    Objects.requireNonNull(definition, "definition must not be null");
    recipesById.put(definition.id(), definition);
  }

  public Optional<RecipeDefinition> findById(String id) {
    if (id == null || id.isBlank()) {
      return Optional.empty();
    }
    return Optional.ofNullable(recipesById.get(id.trim()));
  }

  public List<RecipeDefinition> allRecipes() {
    return List.copyOf(recipesById.values());
  }
}
