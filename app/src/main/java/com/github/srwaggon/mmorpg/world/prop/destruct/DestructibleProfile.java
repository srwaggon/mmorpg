package com.github.srwaggon.mmorpg.world.prop.destruct;

import com.github.srwaggon.mmorpg.world.prop.deplete.DepletionProfile;
import com.github.srwaggon.mmorpg.world.prop.harvest.HarvestYield;
import com.github.srwaggon.mmorpg.world.prop.harvest.ToolRequirement;

import java.util.List;
import java.util.Objects;

public record DestructibleProfile(
    int maxHitPoints,
    ToolRequirement toolRequirement,
    List<HarvestYield> drops,
    DepletionProfile depletionProfile
) {
  public DestructibleProfile {
    if (maxHitPoints < 1) {
      throw new IllegalArgumentException("maxHitPoints must be at least 1");
    }
    toolRequirement = toolRequirement != null ? toolRequirement : ToolRequirement.none();
    drops = drops == null ? List.of() : List.copyOf(drops);
    Objects.requireNonNull(depletionProfile, "depletionProfile must not be null");
  }
}
