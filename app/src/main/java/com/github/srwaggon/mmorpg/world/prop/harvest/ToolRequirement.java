package com.github.srwaggon.mmorpg.world.prop.harvest;

import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemType;
import com.github.srwaggon.mmorpg.item.Tags;

import org.jspecify.annotations.Nullable;

public record ToolRequirement(
    ToolInfluenceMode mode,
    ToolLocation location,
    @Nullable String requiredItemId,
    @Nullable ItemType requiredItemType,
    @Nullable String requiredTag,
    int durabilityCost,
    float enhancementYieldMultiplier
) {
  public ToolRequirement {
    mode = mode != null ? mode : ToolInfluenceMode.NONE;
    location = location != null ? location : ToolLocation.EQUIPPED;
    if (durabilityCost < 0) {
      throw new IllegalArgumentException("durabilityCost must be non-negative");
    }
    if (enhancementYieldMultiplier <= 0f) {
      enhancementYieldMultiplier = 1f;
    }
    requiredTag = requiredTag != null ? Tags.normalize(requiredTag) : null;
  }

  public static ToolRequirement none() {
    return new ToolRequirement(ToolInfluenceMode.NONE, ToolLocation.EQUIPPED, null, null, null, 0, 1f);
  }

  public boolean matches(ItemDefinition item) {
    if (item == null) {
      return false;
    }
    if (requiredItemId != null && !requiredItemId.equals(item.id())) {
      return false;
    }
    if (requiredItemType != null && requiredItemType != item.type()) {
      return false;
    }
    return requiredTag == null || item.hasTag(requiredTag);
  }
}
