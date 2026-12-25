package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.WarpData;
import com.github.srwaggon.mmorpg.world.map.tile.TileMap;
import com.github.srwaggon.mmorpg.world.map.tile.TilePalette;

import java.util.EnumMap;

public class MapService {

  private final Repository<MapData, String> mapRepository;
  private final TilePalette tilePalette;

  public MapService(
      Repository<MapData, String> mapRepository,
      TilePalette tilePalette
  ) {
    this.mapRepository = mapRepository;
    this.tilePalette = tilePalette;
  }

  public void save(TileMap tileMap) {
    MapData mapData = mapRepository.findById(tileMap.id).orElseGet(MapData::new);

    mapData.setId(tileMap.id);
    mapData.setTileSize(TileMap.TILE_SIZE);
    tileMap.getWorldCoordinate().ifPresent(mapData::setWorldCoordinate);
    mapData.setNeighbors(new EnumMap<>(tileMap.neighbors()));

    TilePalette.EncodedGrid encoded = tilePalette.encodeGrid(tileMap.tiles());
    mapData.setRows(encoded.rows());
    mapData.setPalette(encoded.localPalette().isEmpty() ? null : encoded.localPalette());
    mapData.setWarps(WarpData.extractWarps(tileMap.tiles()));

    mapRepository.save(mapData);
  }

}
