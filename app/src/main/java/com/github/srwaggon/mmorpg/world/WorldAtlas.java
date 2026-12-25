package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.map.MapData;
import com.github.srwaggon.mmorpg.world.map.tile.TileMap;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class WorldAtlas {

  private final Map<WorldCoordinate, String> mapIdsByCoordinate = new ConcurrentHashMap<>();

  public void indexAll(Repository<MapData, String> mapRepository) {
    mapRepository.findAll().forEach(this::register);
  }

  public void register(MapData mapData) {
    if (mapData != null && mapData.getId() != null && mapData.getWorldCoordinate() != null) {
      mapIdsByCoordinate.put(mapData.getWorldCoordinate(), mapData.getId());
    }
  }

  public void register(TileMap tileMap) {
    if (tileMap != null) {
      tileMap.getWorldCoordinate().ifPresent(coordinate -> mapIdsByCoordinate.put(coordinate, tileMap.id));
    }
  }

  public Optional<String> findMapIdAt(WorldCoordinate coordinate) {
    if (coordinate == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(mapIdsByCoordinate.get(coordinate));
  }
}
