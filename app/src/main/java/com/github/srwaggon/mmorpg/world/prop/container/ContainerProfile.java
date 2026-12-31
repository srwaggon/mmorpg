package com.github.srwaggon.mmorpg.world.prop.container;

import com.github.srwaggon.mmorpg.world.prop.harvest.HarvestYield;

import java.util.List;

public record ContainerProfile(
    int capacity,
    boolean allowDeposits,
    List<HarvestYield> initialItems
) {
  public ContainerProfile {
    if (capacity < 1) {
      throw new IllegalArgumentException("Container capacity must be at least 1");
    }
    initialItems = initialItems == null ? List.of() : List.copyOf(initialItems);
  }
}
