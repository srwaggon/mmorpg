package com.github.srwaggon.mmorpg.world.map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.persistence.Identifiable;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.WarpData;
import com.github.srwaggon.mmorpg.world.WarpTarget;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec;
import com.github.srwaggon.mmorpg.world.map.tile.TileGridCodec.TileDefinition;
import com.github.srwaggon.mmorpg.world.map.tile.TilePalette;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MapData implements Identifiable<String> {

  private String id;
  private int tileSize;
  private WorldCoordinate worldCoordinate;
  private Map<CardinalDirection, String> neighbors;
  private Map<String, TileDefinition> legend;
  private List<List<String>> grid;
  private List<String> rows;
  private List<ActorSpawn> spawns;
  private Map<Character, String> palette;
  private List<WarpData> warps = new ArrayList<>();

  public MapData() {
  }

  @Override
  public String getId() {
    return id;
  }

  @Override
  public void setId(String id) {
    this.id = id;
  }

  public int getTileSize() {
    return tileSize;
  }

  public void setTileSize(int tileSize) {
    this.tileSize = tileSize;
  }

  public Map<CardinalDirection, String> getNeighbors() {
    return neighbors;
  }

  public void setNeighbors(Map<CardinalDirection, String> neighbors) {
    this.neighbors = neighbors;
  }

  public Map<String, TileDefinition> getLegend() {
    return legend;
  }

  public void setLegend(Map<String, TileDefinition> legend) {
    this.legend = legend;
  }

  public List<List<String>> getGrid() {
    return grid;
  }

  public void setGrid(List<List<String>> grid) {
    this.grid = grid;
  }

  public List<String> getRows() {
    return rows;
  }

  public void setRows(List<String> rows) {
    this.rows = rows;
  }

  public List<ActorSpawn> getSpawns() {
    return spawns != null ? spawns : List.of();
  }

  public void setSpawns(List<ActorSpawn> spawns) {
    this.spawns = spawns;
  }

  public WorldCoordinate getWorldCoordinate() {
    return worldCoordinate;
  }

  public void setWorldCoordinate(WorldCoordinate worldCoordinate) {
    this.worldCoordinate = worldCoordinate;
  }

  public Map<Character, String> getPalette() {
    return palette;
  }

  public void setPalette(Map<Character, String> palette) {
    this.palette = palette;
  }

  public List<WarpData> getWarps() {
    return warps;
  }

  public void setWarps(List<WarpData> warps) {
    this.warps = warps;
  }

  public TileMap toTileMap(TilePalette tilePalette) {
    Tile[][] resolvedTiles = hasStructuredGrid()
        ? TileGridCodec.decode(legend, grid)
        : decodeLegacyAsciiGrid(tilePalette);

    applyWarps(resolvedTiles);

    TileMap tileMap = new TileMap(id, resolvedTiles);
    tileMap.setSpawns(getSpawns());
    tileMap.setWorldCoordinate(worldCoordinate);
    if (neighbors != null) {
      neighbors.forEach(tileMap::connectNeighbor);
    }
    return tileMap;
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
