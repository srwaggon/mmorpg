package com.github.srwaggon.mmorpg.world.prop.deplete;

import org.jspecify.annotations.Nullable;

public record DepletionProfile(
    DepletionMode mode,
    @Nullable String depletedSpriteId,
    boolean blocksWalkingWhenDepleted,
    @Nullable Long respawnDurationMs
) {
  public DepletionProfile {
    mode = mode != null ? mode : DepletionMode.DISAPPEAR;
    if (mode == DepletionMode.SWITCH_SPRITE && (depletedSpriteId == null || depletedSpriteId.isBlank())) {
      throw new IllegalArgumentException("depletedSpriteId is required when DepletionMode is SWITCH_SPRITE");
    }
  }

  public boolean canRespawn() {
    return respawnDurationMs != null && respawnDurationMs > 0L;
  }
}
