package com.github.srwaggon.mmorpg.item.ground;

import com.github.srwaggon.mmorpg.item.stack.ItemStack;

import java.util.Objects;

public class GroundItem {

  public static final long DEFAULT_DESPAWN_MS = 120_000L;

  public final String id;
  public final String mapId;
  public final float x;
  public final float y;
  public final ItemStack stack;
  public final long spawnedAtMs;
  public final long expiresAtMs;

  public GroundItem(
      String id,
      String mapId,
      float x,
      float y,
      ItemStack stack,
      long spawnedAtMs,
      long expiresAtMs
  ) {
    this.id = Objects.requireNonNull(id, "id must not be null");
    this.mapId = Objects.requireNonNull(mapId, "mapId must not be null");
    this.x = x;
    this.y = y;
    this.stack = Objects.requireNonNull(stack, "stack must not be null");
    this.spawnedAtMs = spawnedAtMs;
    this.expiresAtMs = expiresAtMs;
  }

  public boolean isExpired(long nowMs) {
    return nowMs >= expiresAtMs;
  }
}
