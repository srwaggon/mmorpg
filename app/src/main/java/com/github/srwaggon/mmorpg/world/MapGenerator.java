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
  private final WorldAtlas worldAtlas;

  public MapGenerator(
      Repository<MapData, String> mapRepository,
      TilePalette tilePalette,
      WorldAtlas worldAtlas
  ) {
    this.mapRepository = mapRepository;
    this.tilePalette = tilePalette;
    this.worldAtlas = worldAtlas;
  }

  public TileMap generateMap(GameState gameState, TileMap originMap, CardinalDirection exitDirection) {
    Optional<WorldCoordinate> targetCoordinate = originMap.getWorldCoordinate().map(originCoord -> originCoord.step(exitDirection));

    if (targetCoordinate.isPresent()) {
      Optional<TileMap> existingOrLoaded = resolveExistingAt(gameState, targetCoordinate.get());
      if (existingOrLoaded.isPresent()) {
        linkBidirectionally(originMap, existingOrLoaded.get(), exitDirection);
        return existingOrLoaded.get();
      }
    }

    TileMap generatedMap = createAndPersistAt(
        gameState,
        targetCoordinate.orElse(null),
        originMap.getWidthTiles(),
        originMap.getHeightTiles()
    );
    linkBidirectionally(originMap, generatedMap, exitDirection);
    return generatedMap;
  }

  public TileMap getOrGenerateAt(GameState gameState, WorldCoordinate targetCoordinate) {
    return resolveExistingAt(gameState, targetCoordinate)
        .orElseGet(() -> createAndPersistAt(
            gameState,
            targetCoordinate,
            STANDARD_WIDTH_TILES,
            STANDARD_HEIGHT_TILES
        ));
  }

  public Optional<TileMap> resolveExistingAt(GameState gameState, WorldCoordinate coordinate) {
    return gameState.findMapAt(coordinate)
        .or(() -> worldAtlas.findMapIdAt(coordinate).flatMap(gameState::getOrLoadMap));
  }

  private TileMap createAndPersistAt(
      GameState gameState,
      WorldCoordinate targetCoordinate,
      int widthTiles,
      int heightTiles
  ) {
    String mapId = newMapId(targetCoordinate);
    Tile[][] blankGrid = createBlankMap(widthTiles, heightTiles);
    TileMap generatedMap = new TileMap(mapId, blankGrid);

    if (targetCoordinate != null) {
      generatedMap.setWorldCoordinate(targetCoordinate);
      worldAtlas.register(generatedMap);
      stitchAdjacentAtlasNeighbors(gameState, generatedMap, targetCoordinate);
    }

    gameState.addMap(generatedMap);
    persistMap(generatedMap);
    return generatedMap;
  }

  private void stitchAdjacentAtlasNeighbors(
      GameState gameState,
      TileMap generatedMap,
      WorldCoordinate coordinate
  ) {
    for (CardinalDirection direction : CardinalDirection.values()) {
      worldAtlas.findMapIdAt(coordinate.step(direction)).ifPresent(neighborId -> {
        generatedMap.connectNeighbor(direction, neighborId);
        gameState.getMap(neighborId).ifPresent(activeNeighbor -> {
          activeNeighbor.connectNeighbor(direction.opposite(), generatedMap.id);
          persistMap(activeNeighbor);
        });
      });
    }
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
        grid[row][column] = Tile.DEFAULT_TILE;
      }
    }
    return grid;
  }

  private void persistMap(TileMap tileMap) {
    MapData mapData = mapRepository.findById(tileMap.id)
        .orElseGet(MapData::new);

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

  private String newMapId(WorldCoordinate targetCoordinate) {
    if (targetCoordinate == null) {
      return Identities.newUnique("map-", "");
    }
    String baseId = targetCoordinate.stringId();
    if (mapRepository.findById(baseId).isEmpty()) {
      return baseId;
    }
    return Identities.newUnique(baseId + "-", "");
  }

}
