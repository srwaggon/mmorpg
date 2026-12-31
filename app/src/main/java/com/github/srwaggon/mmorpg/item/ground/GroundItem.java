package com.github.srwaggon.mmorpg.item.ground;

import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.world.entity.Expiring;
import com.github.srwaggon.mmorpg.world.entity.Identifiable;
import com.github.srwaggon.mmorpg.world.entity.Positioned;
import com.github.srwaggon.mmorpg.world.entity.WorldEntity;

import java.util.Objects;

public record GroundItem(
    String id,
    String mapId,
    float x,
    float y,
    ItemStack stack,
    long spawnedAtMs,
    long expiresAtMs
) implements Identifiable<String>, WorldEntity, Positioned, Expiring {

  public static final long DEFAULT_DESPAWN_MS = 120_000L;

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

  @Override
  public boolean isOnMap(String mapId) {
    return WorldEntity.super.isOnMap(mapId);
  }
}
