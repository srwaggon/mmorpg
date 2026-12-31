package com.github.srwaggon.mmorpg.world.prop.profile;

import org.jspecify.annotations.Nullable;

public record LockProfile(
    @Nullable String requiredItemId,
    @Nullable String requiredTag,
    boolean consumeKey,
    boolean relockOnRespawn,
    @Nullable String lockedMessage,
    boolean ownerBypassesLock,
    boolean allowPlayerRelock,
    boolean autoRelockOnClose,
    boolean canOwnerSetAutoRelock
) {
  public LockProfile {
    boolean hasItemId = requiredItemId != null && !requiredItemId.isBlank();
    boolean hasTag = requiredTag != null && !requiredTag.isBlank();
    if (!hasItemId && !hasTag) {
      throw new IllegalArgumentException("LockProfile requires either requiredItemId or requiredTag");
    }
    requiredItemId = hasItemId ? requiredItemId.trim() : null;
    requiredTag = hasTag ? requiredTag.trim() : null;
  }
}
