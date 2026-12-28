package com.github.srwaggon.mmorpg.world.prop;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class PropRegistry {

  private final Map<String, PropDefinition> definitionsById;

  public PropRegistry(Collection<PropDefinition> definitions) {
    Objects.requireNonNull(definitions, "definitions must not be null");
    Map<String, PropDefinition> index = new LinkedHashMap<>();
    for (PropDefinition definition : definitions) {
      index.put(definition.id(), definition);
    }
    this.definitionsById = Collections.unmodifiableMap(index);
  }

  public Optional<PropDefinition> findById(String definitionId) {
    if (definitionId == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(definitionsById.get(definitionId));
  }

  public PropDefinition requireById(String definitionId) {
    return findById(definitionId)
        .orElseThrow(() -> new IllegalArgumentException("Unknown world object id: " + definitionId));
  }

  public List<PropDefinition> allDefinitions() {
    return List.copyOf(definitionsById.values());
  }
}
