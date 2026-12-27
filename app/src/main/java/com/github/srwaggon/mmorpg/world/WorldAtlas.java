package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.map.TileMapRecord;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class WorldAtlas {

  private final Map<WorldCoordinate, String> mapIdsByCoordinate = new ConcurrentHashMap<>();

  public void indexAll(Repository<TileMapRecord, String> tileMapRepository) {
    tileMapRepository.findAll().forEach(this::register);
  }

  public void register(TileMapRecord tileMapRecord) {
    if (tileMapRecord != null && tileMapRecord.id() != null && tileMapRecord.worldCoordinate() != null) {
      mapIdsByCoordinate.put(tileMapRecord.worldCoordinate(), tileMapRecord.id());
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
