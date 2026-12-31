package com.github.srwaggon.mmorpg.world.prop.harvest;

import com.github.srwaggon.mmorpg.world.prop.deplete.DepletionProfile;

import java.util.List;
import java.util.Objects;

public record HarvestableProfile(
    int maxCharges,
    ToolRequirement toolRequirement,
    List<HarvestYield> yields,
    boolean grantDirectlyToInventory,
    DepletionProfile depletionProfile
) {
  public HarvestableProfile {
    if (maxCharges < 1) {
      throw new IllegalArgumentException("maxCharges must be at least 1");
    }
    toolRequirement = toolRequirement != null ? toolRequirement : ToolRequirement.none();
    yields = yields == null ? List.of() : List.copyOf(yields);
    Objects.requireNonNull(depletionProfile, "depletionProfile must not be null");
  }
}
