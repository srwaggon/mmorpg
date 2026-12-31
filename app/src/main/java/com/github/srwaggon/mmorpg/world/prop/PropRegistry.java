package com.github.srwaggon.mmorpg.world.prop;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class PropRegistry {

  private final Map<String, PropDefinition> definitionsById = new ConcurrentHashMap<>();

  public PropRegistry(Collection<PropDefinition> definitions) {
    if (definitions != null) {
      for (PropDefinition definition : definitions) {
        register(definition);
      }
    }
  }

  public void register(PropDefinition definition) {
    Objects.requireNonNull(definition, "definition must not be null");
    definitionsById.put(definition.id(), definition);
  }

  public Optional<PropDefinition> findById(String id) {
    if (id == null || id.isBlank()) {
      return Optional.empty();
    }
    return Optional.ofNullable(definitionsById.get(id.trim()));
  }

  public List<PropDefinition> allDefinitions() {
    return List.copyOf(definitionsById.values());
  }

  public boolean remove(String definitionId) {
    if (definitionId == null || definitionId.isBlank()) {
      return false;
    }
    return definitionsById.remove(definitionId.trim()) != null;
  }

}
