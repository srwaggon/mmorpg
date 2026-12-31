package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec.EncodedTileGrid;
import com.github.srwaggon.mmorpg.prop.Prop;
import com.github.srwaggon.mmorpg.prop.PropPlacement;
import com.github.srwaggon.mmorpg.world.map.tile.warp.WarpData;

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

    List<PropPlacement> propPlacements = tileMap.props().stream()
        .filter(prop -> !prop.isEphemeral())
        .map(Prop::toPlacement)
        .toList();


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
        warps.isEmpty() ? null : warps,
        propPlacements.isEmpty() ? null : propPlacements
    );

    tileMapRepository.save(tileMapRecord);
  }

}
