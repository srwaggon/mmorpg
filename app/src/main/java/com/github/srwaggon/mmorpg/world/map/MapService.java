package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.WarpData;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec.EncodedTileGrid;

import java.util.ArrayList;
import java.util.EnumMap;

public class MapService {

  private final Repository<MapData, String> mapRepository;

  public MapService(
      Repository<MapData, String> mapRepository
  ) {
    this.mapRepository = mapRepository;
  }

  public void save(TileMap tileMap) {
    MapData mapData = mapRepository.findById(tileMap.id).orElseGet(MapData::new);

    mapData.setId(tileMap.id);
    mapData.setTileSize(TileMap.TILE_SIZE);
    tileMap.getWorldCoordinate().ifPresent(mapData::setWorldCoordinate);
    mapData.setNeighbors(new EnumMap<>(tileMap.neighbors()));

    EncodedTileGrid encoded = TileGridCodec.encode(tileMap.tiles());
    mapData.setLegend(encoded.legend());
    mapData.setGrid(encoded.grid());
    mapData.setRows(null);
    mapData.setPalette(null);
    mapData.setWarps(WarpData.extractWarps(tileMap.tiles()));
    mapData.setSpawns(new ArrayList<>(tileMap.spawns()));

    mapRepository.save(mapData);
  }

}
