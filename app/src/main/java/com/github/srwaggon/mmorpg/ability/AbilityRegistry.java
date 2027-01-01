package com.github.srwaggon.mmorpg.ability;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class AbilityRegistry {

  private final Map<String, AbilityDefinition> definitionsById = new ConcurrentHashMap<>();

  public AbilityRegistry(Collection<AbilityDefinition> definitions) {
    if (definitions != null) {
      for (AbilityDefinition definition : definitions) {
        register(definition);
      }
    }
  }

  public void register(AbilityDefinition definition) {
    Objects.requireNonNull(definition, "definition must not be null");
    definitionsById.put(definition.id(), definition);
  }

  public Optional<AbilityDefinition> findById(String id) {
    if (id == null || id.isBlank()) {
      return Optional.empty();
    }
    return Optional.ofNullable(definitionsById.get(id.trim()));
  }

  public List<AbilityDefinition> allDefinitions() {
    return List.copyOf(definitionsById.values());
  }
}
