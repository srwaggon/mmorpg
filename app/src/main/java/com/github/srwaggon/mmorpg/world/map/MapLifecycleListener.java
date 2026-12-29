package com.github.srwaggon.mmorpg.world.map;

@FunctionalInterface
public interface MapLifecycleListener {
  void onMapUnloading(TileMap tileMap);
}
