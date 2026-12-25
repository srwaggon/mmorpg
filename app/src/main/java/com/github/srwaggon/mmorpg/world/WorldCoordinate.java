package com.github.srwaggon.mmorpg.world;

import org.jspecify.annotations.NonNull;

import java.util.Optional;

public record WorldCoordinate(String worldId, int x, int y) {
  public WorldCoordinate step(CardinalDirection direction) {
    return new WorldCoordinate(this.worldId, this.x + direction.stepX, this.y + direction.stepY);
  }

  public @NonNull String stringId() {
    return String.format("%s_%d_%d", worldId(), x(), y());
  }

  public static Optional<WorldCoordinate> tryParse(String rawMapId) {
    if (rawMapId == null || rawMapId.isBlank()) {
      return Optional.empty();
    }

    int lastUnderscore = rawMapId.lastIndexOf('_');
    if (lastUnderscore <= 0) {
      return Optional.empty();
    }

    int secondLastUnderscore = rawMapId.lastIndexOf('_', lastUnderscore - 1);
    if (secondLastUnderscore <= 0) {
      return Optional.empty();
    }

    String worldId = rawMapId.substring(0, secondLastUnderscore);
    if (worldId.isBlank()) {
      return Optional.empty();
    }

    try {
      int x = Integer.parseInt(rawMapId.substring(secondLastUnderscore + 1, lastUnderscore));
      int y = Integer.parseInt(rawMapId.substring(lastUnderscore + 1));
      return Optional.of(new WorldCoordinate(worldId, x, y));
    } catch (NumberFormatException ignored) {
      return Optional.empty();
    }
  }
}
