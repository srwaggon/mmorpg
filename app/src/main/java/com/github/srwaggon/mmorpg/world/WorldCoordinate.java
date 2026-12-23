package com.github.srwaggon.mmorpg.world;

public record WorldCoordinate(String worldId, int x, int y) {
  public WorldCoordinate step(CardinalDirection direction) {
    return new WorldCoordinate(this.worldId, this.x + direction.stepX, this.y + direction.stepY);
  }
}
