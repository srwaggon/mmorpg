package com.github.srwaggon.mmorpg.simulation.movement;

import com.github.srwaggon.mmorpg.world.WorldCoordinate;

public sealed interface TeleportDestination {
  float targetX();
  float targetY();
  boolean allowMapGeneration();

  record ByMapId(
      String mapId,
      float targetX,
      float targetY,
      boolean allowMapGeneration
  ) implements TeleportDestination {
    public ByMapId(String mapId, float targetX, float targetY) {
      this(mapId, targetX, targetY, false);
    }
  }

  record ByCoordinate(
      WorldCoordinate coordinate,
      float targetX,
      float targetY,
      boolean allowMapGeneration
  ) implements TeleportDestination {
    public ByCoordinate(WorldCoordinate coordinate, float targetX, float targetY) {
      this(coordinate, targetX, targetY, true);
    }
  }
}
