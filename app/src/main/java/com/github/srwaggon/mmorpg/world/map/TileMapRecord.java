package com.github.srwaggon.mmorpg.world.map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec.TileDefinition;
import com.github.srwaggon.mmorpg.world.map.tile.TilePalette;
import com.github.srwaggon.mmorpg.prop.Prop;
import com.github.srwaggon.mmorpg.prop.PropPlacement;
import com.github.srwaggon.mmorpg.prop.PropRegistry;
import com.github.srwaggon.mmorpg.prop.container.PropContainerInitializer;
import com.github.srwaggon.mmorpg.world.map.tile.warp.WarpData;
import com.github.srwaggon.mmorpg.world.map.tile.warp.WarpTarget;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TileMapRecord(
    String id,
    int tileSize,
    WorldCoordinate worldCoordinate,
    Map<CardinalDirection, String> neighbors,
    Map<String, TileDefinition> legend,
    List<List<String>> grid,
    List<String> rows,
    List<ActorSpawn> spawns,
    Map<Character, String> palette,
    @Nullable List<WarpData> warps,
    @Nullable List<PropPlacement> props
) {

  public TileMapRecord {
    spawns = spawns == null ? List.of() : List.copyOf(spawns);
    props = props == null ? List.of() : List.copyOf(props);
  }

  public TileMap toTileMap(
      TilePalette tilePalette,
      PropRegistry propRegistry,
      PropContainerInitializer containerInitializer
  ) {
    Tile[][] resolvedTiles = hasStructuredGrid()
        ? TileGridCodec.decode(legend, grid)
        : decodeLegacyAsciiGrid(tilePalette);

    applyWarps(resolvedTiles);

    TileMap tileMap = new TileMap(id, resolvedTiles);
    tileMap.setSpawns(spawns);
    tileMap.setWorldCoordinate(worldCoordinate);
    if (neighbors != null) {
      neighbors.forEach(tileMap::connectNeighbor);
    }
    hydrateProps(tileMap, propRegistry, containerInitializer);
    return tileMap;
  }

  private void hydrateProps(TileMap tileMap, PropRegistry propRegistry, PropContainerInitializer containerInitializer) {
    for (PropPlacement placement : props) {
      propRegistry.findById(placement.definitionId()).ifPresent(definition ->
          {
            Prop prop = new Prop(
                placement.id(),
                tileMap.id,
                definition,
                placement.x(),
                placement.y(),
                placement.customText()
            );
            tileMap.addProp(prop);
            containerInitializer.populateInitialItems(prop);
          }
      );
    }
  }

  private boolean hasStructuredGrid() {
    return legend != null && grid != null;
  }

  private Tile[][] decodeLegacyAsciiGrid(TilePalette tilePalette) {
    List<String> safeRows = rows != null ? rows : List.of();
    int heightTiles = safeRows.size();
    int widthTiles = heightTiles > 0 ? safeRows.getFirst().length() : 0;
    Tile[][] resolvedTiles = new Tile[heightTiles][widthTiles];

    for (int row = 0; row < heightTiles; row++) {
      String line = safeRows.get(row);
      for (int column = 0; column < widthTiles; column++) {
        char symbol = (column < line.length()) ? line.charAt(column) : ' ';
        resolvedTiles[row][column] = tilePalette.resolveSymbol(symbol, palette);
      }
    }
    return resolvedTiles;
  }

  private void applyWarps(Tile[][] resolvedTiles) {
    if (warps == null) {
      return;
    }
    for (WarpData warp : warps) {
      if (warp.tileY() >= 0 && warp.tileY() < resolvedTiles.length
          && warp.tileX() >= 0 && warp.tileX() < resolvedTiles[warp.tileY()].length) {
        Tile existing = resolvedTiles[warp.tileY()][warp.tileX()];
        resolvedTiles[warp.tileY()][warp.tileX()] = existing.withWarpTarget(
            new WarpTarget(
                warp.targetMapId(),
                warp.worldCoordinate(),
                warp.targetTileX(),
                warp.targetTileY()
            )
        );
      }
    }
  }
}
