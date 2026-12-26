package com.github.srwaggon.mmorpg.item;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class ItemRegistry {

  private final Map<String, ItemDefinition> itemsById;

  public ItemRegistry(Collection<ItemDefinition> definitions) {
    Objects.requireNonNull(definitions, "definitions must not be null");
    Map<String, ItemDefinition> index = new LinkedHashMap<>();
    for (ItemDefinition definition : definitions) {
      index.put(definition.getId(), definition);
    }
    this.itemsById = Collections.unmodifiableMap(index);
  }

  public Optional<ItemDefinition> findById(String itemId) {
    if (itemId == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(itemsById.get(itemId));
  }

  public ItemDefinition requireById(String itemId) {
    return findById(itemId)
        .orElseThrow(() -> new IllegalArgumentException("Unknown itemId: " + itemId));
  }

  public List<ItemDefinition> allItems() {
    return List.copyOf(itemsById.values());
  }
}
