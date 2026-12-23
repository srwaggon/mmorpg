package com.github.srwaggon.mmorpg.simulation;

public interface Positioned {

  String mapId();

  float x();

  float y();

  void moveTo(String mapId, float x, float y);

  default boolean canGenerateMaps() {
    return false;
  }
}
