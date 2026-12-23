package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.persistence.Identifiable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MapData implements Identifiable<String> {

  private String id;
  private int tileSize;
  private WorldCoordinate worldCoordinate;
  private Map<CardinalDirection, String> neighbors;
  private List<String> rows;
  private List<ActorSpawn> spawns;
  private Map<Character, String> palette = new ConcurrentHashMap<>();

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

  public TileMap toTileMap(TilePalette tilePalette) {
    int heightTiles = rows.size();
    int widthTiles = heightTiles > 0 ? rows.get(0).length() : 0;
    Tile[][] grid = new Tile[heightTiles][widthTiles];

    for (int row = 0; row < heightTiles; row++) {
      String line = rows.get(row);
      for (int column = 0; column < widthTiles; column++) {
        char symbol = (column < line.length()) ? line.charAt(column) : Tile.stone().toSymbol();
        grid[row][column] = tilePalette.resolveSymbol(symbol, palette);
      }
    }

    TileMap tileMap = new TileMap(id, grid);
    tileMap.setWorldCoordinate(worldCoordinate);
    if (neighbors != null) {
      neighbors.forEach(tileMap::connectNeighbor);
    }
    return tileMap;
  }

}
