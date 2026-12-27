package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.WarpData;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec.EncodedTileGrid;

import java.util.List;
import java.util.Map;

public class MapService {

  private final Repository<TileMapRecord, String> tileMapRepository;

  public MapService(Repository<TileMapRecord, String> tileMapRepository) {
    this.tileMapRepository = tileMapRepository;
  }

  public void save(TileMap tileMap) {
    EncodedTileGrid encoded = TileGridCodec.encode(tileMap.tiles());
    Map<CardinalDirection, String> neighbors =
        tileMap.neighbors().isEmpty() ? null : Map.copyOf(tileMap.neighbors());

    List<WarpData> warps = WarpData.extractWarps(tileMap.tiles());

    TileMapRecord tileMapRecord = new TileMapRecord(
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

    tileMapRepository.save(tileMapRecord);
  }

}
