package com.github.srwaggon.mmorpg.world.entity;

public interface WorldEntity extends Identifiable<String>{
  String mapId();

  default boolean isOnMap(String mapId) {
    return mapId().equals(mapId);
  }
}
