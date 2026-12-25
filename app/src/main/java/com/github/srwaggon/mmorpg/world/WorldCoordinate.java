package com.github.srwaggon.mmorpg.world;

import org.jspecify.annotations.NonNull;

public record WorldCoordinate(String worldId, int x, int y) {
  public WorldCoordinate step(CardinalDirection direction) {
    return new WorldCoordinate(this.worldId, this.x + direction.stepX, this.y + direction.stepY);
  }

  public @NonNull String stringId() {
    return String.format("%s_%d_%d", worldId(), x(), y());
  }
}
