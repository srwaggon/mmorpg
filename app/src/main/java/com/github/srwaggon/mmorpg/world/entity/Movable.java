package com.github.srwaggon.mmorpg.world.entity;

public interface Movable extends Positioned {

  void moveTo(String mapId, float x, float y);

  default boolean canGenerateMaps() {
    return false;
  }

}
