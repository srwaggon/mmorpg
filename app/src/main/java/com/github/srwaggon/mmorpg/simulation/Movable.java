package com.github.srwaggon.mmorpg.simulation;

public interface Movable extends Collidable {
  void moveTo(String mapId, float x, float y);

  default boolean canGenerateMaps() {
    return false;
  }
}
