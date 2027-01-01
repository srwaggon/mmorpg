package com.github.srwaggon.mmorpg.effect;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class StatusEffectRegistry {

  private final Map<String, StatusEffectDefinition> definitionsById = new ConcurrentHashMap<>();

  public StatusEffectRegistry(Collection<StatusEffectDefinition> definitions) {
    if (definitions != null) {
      for (StatusEffectDefinition definition : definitions) {
        register(definition);
      }
    }
  }

  public void register(StatusEffectDefinition definition) {
    Objects.requireNonNull(definition, "definition must not be null");
    definitionsById.put(definition.id(), definition);
  }

  public Optional<StatusEffectDefinition> findById(String id) {
    if (id == null || id.isBlank()) {
      return Optional.empty();
    }
    return Optional.ofNullable(definitionsById.get(id.trim()));
  }

  public List<StatusEffectDefinition> allDefinitions() {
    return List.copyOf(definitionsById.values());
  }
}
