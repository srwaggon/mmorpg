package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.WarpData;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec.EncodedTileGrid;

import java.util.List;
import java.util.Map;

public class MapService {

  private final Repository<MapData, String> mapRepository;

  public MapService(Repository<MapData, String> mapRepository) {
    this.mapRepository = mapRepository;
  }

  public void save(TileMap tileMap) {
    EncodedTileGrid encoded = TileGridCodec.encode(tileMap.tiles());
    Map<CardinalDirection, String> neighbors =
        tileMap.neighbors().isEmpty() ? null : Map.copyOf(tileMap.neighbors());

    List<WarpData> warps = WarpData.extractWarps(tileMap.tiles());

    MapData mapData = new MapData(
        tileMap.id,
        TileMap.TILE_SIZE,
        tileMap.getWorldCoordinate().orElse(null),
        neighbors,
        encoded.legend(),
        encoded.grid(),
        null,
        List.copyOf(tileMap.spawns()),
        null,
        warps.isEmpty() ? null : warps
    );

    mapRepository.save(mapData);
  }

}
