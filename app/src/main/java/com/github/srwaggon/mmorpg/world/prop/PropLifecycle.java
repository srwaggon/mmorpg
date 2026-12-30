package com.github.srwaggon.mmorpg.world.prop;

import org.jspecify.annotations.Nullable;

public record PropLifecycle(
    @Nullable String ownerActorId,
    boolean ephemeral,
    @Nullable Long spawnedAtEpochMs,
    @Nullable Long expiresAtEpochMs
) {
  public static PropLifecycle permanent() {
    return new PropLifecycle(null, false, null, null);
  }

  public static PropLifecycle temporary(@Nullable String ownerActorId, long nowMs, @Nullable Long ttlMs) {
    Long expiresAt = (ttlMs != null && ttlMs > 0) ? nowMs + ttlMs : null;
    return new PropLifecycle(ownerActorId, true, nowMs, expiresAt);
  }
}
