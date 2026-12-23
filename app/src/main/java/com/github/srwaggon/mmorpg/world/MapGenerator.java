package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.utilities.Identities;

import java.util.EnumMap;
import java.util.Optional;

public class MapGenerator {

  public static final int STANDARD_WIDTH_TILES = 25;
  public static final int STANDARD_HEIGHT_TILES = 20;

  private final Repository<MapData, String> mapRepository;
  private final TilePalette tilePalette;

  public MapGenerator(Repository<MapData, String> mapRepository, TilePalette tilePalette) {
    this.mapRepository = mapRepository;
    this.tilePalette = tilePalette;
  }

  public TileMap generateMap(GameState gameState, TileMap originMap, CardinalDirection exitDirection) {
    Optional<WorldCoordinate> targetCoordinate = originMap.getWorldCoordinate().map(originCoord -> originCoord.step(exitDirection));

    if (targetCoordinate.isPresent()) {
      Optional<TileMap> existingMap = gameState.findMapAt(targetCoordinate.get());
      if (existingMap.isPresent()) {
        linkBidirectionally(originMap, existingMap.get(), exitDirection);
        return existingMap.get();
      }
    }

    String generatedMapId = Identities.newUnique("map-", "");
    Tile[][] blankGrid = createBlankMap(originMap.getWidthTiles(), originMap.getHeightTiles());
    TileMap generatedMap = new TileMap(generatedMapId, blankGrid);
    targetCoordinate.ifPresent(generatedMap::setWorldCoordinate);
    gameState.addMap(generatedMap);
    linkBidirectionally(originMap, generatedMap, exitDirection);
    return generatedMap;
  }

  private void linkBidirectionally(TileMap originMap, TileMap destinationMap, CardinalDirection exitDirection) {
    originMap.connectNeighbor(exitDirection, destinationMap.id);
    destinationMap.connectNeighbor(exitDirection.opposite(), originMap.id);
    persistMap(destinationMap);
    persistMap(originMap);
  }

  private Tile[][] createBlankMap(int width, int height) {
    Tile[][] grid = new Tile[height][width];
    for (int row = 0; row < height; row++) {
      for (int column = 0; column < width; column++) {
        grid[row][column] = Tile.grass();
      }
    }
    return grid;
  }

  private void persistMap(TileMap tileMap) {
    MapData definition = mapRepository.findById(tileMap.id)
        .orElseGet(MapData::new);

    definition.setId(tileMap.id);
    definition.setTileSize(TileMap.TILE_SIZE);
    tileMap.getWorldCoordinate().ifPresent(definition::setWorldCoordinate);
    definition.setNeighbors(new EnumMap<>(tileMap.neighbors()));
    definition.setRows(tileMap.toAsciiRows());

    TilePalette.EncodedGrid encoded = tilePalette.encodeGrid(tileMap.tiles());
    definition.setRows(encoded.rows());
    definition.setPalette(encoded.localPalette().isEmpty() ? null : encoded.localPalette());

    mapRepository.save(definition);
  }

}
