package com.github.srwaggon.mmorpg.simulation.movement;

public interface Positioned {

  String mapId();

  float x();

  float y();

  default boolean isOnMap(String mapId) {
    return mapId().equals(mapId);
  }

  default boolean onSameMapAs(Positioned candidate) {
    return isOnMap(candidate.mapId());
  }
}
