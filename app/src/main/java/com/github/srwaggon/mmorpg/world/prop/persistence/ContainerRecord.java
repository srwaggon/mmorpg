package com.github.srwaggon.mmorpg.world.prop.persistence;

import com.github.srwaggon.mmorpg.item.stack.SavedItemStack;

import java.util.List;
import java.util.Objects;

public record ContainerRecord(
    String propId,
    List<SavedItemStack> slots
) {
  public ContainerRecord {
    Objects.requireNonNull(propId, "propId must not be null");
    slots = slots == null ? List.of() : List.copyOf(slots);
  }
}
