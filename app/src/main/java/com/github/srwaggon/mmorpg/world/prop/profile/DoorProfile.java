package com.github.srwaggon.mmorpg.world.prop.profile;

import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record DoorProfile(
    String openSpriteId,
    boolean startsOpen,
    boolean blocksWalkingWhenOpen,
    boolean blocksProjectilesWhenOpen,
    @Nullable Long autoCloseAfterMs
) {
  public DoorProfile {
    Objects.requireNonNull(openSpriteId, "openSpriteId must not be null");
    if (openSpriteId.isBlank()) {
      throw new IllegalArgumentException("openSpriteId must not be blank");
    }
    if (autoCloseAfterMs != null && autoCloseAfterMs <= 0) {
      throw new IllegalArgumentException("autoCloseAfterMs must be positive when set");
    }
  }
}
