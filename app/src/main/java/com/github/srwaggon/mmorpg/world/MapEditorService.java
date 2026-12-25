package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.persistence.Repository;

import java.util.EnumMap;
import java.util.Optional;

import static com.github.srwaggon.mmorpg.net.Packet.TileUpdatedEvent;

public class MapEditorService {
  private final Repository<MapData, String> mapRepository;
  private final TilePalette tilePalette;

  public MapEditorService(Repository<MapData, String> mapRepository, TilePalette tilePalette) {
    this.mapRepository = mapRepository;
    this.tilePalette = tilePalette;
  }

  public void paintTile(GameState gameState, String mapId, int tileX, int tileY, String templateId) {
    Optional<TileMap> mapOptional = gameState.getMap(mapId);
    Optional<TileTemplate> templateOptional = tilePalette.findTemplate(templateId);

    if (mapOptional.isEmpty() || templateOptional.isEmpty()) {
      return;
    }

    TileMap tileMap = mapOptional.get();
    if (tileX < 0 || tileY < 0 || tileX >= tileMap.getWidthTiles() || tileY >= tileMap.getHeightTiles()) {
      return;
    }

    Tile newTile = templateOptional.get().toTile();
    tileMap.setTile(tileX, tileY, newTile);
    persistMap(tileMap);

    gameState.emit(new TileUpdatedEvent(mapId, tileX, tileY, newTile));
  }

  public Optional<Tile> setTileWarp(
      GameState gameState,
      TileMap tileMap,
      int tileX,
      int tileY,
      String targetMapId,
      int targetTileX,
      int targetTileY
  ) {
    if (tileMap.outOfBounds(tileX, tileY)) {
      return Optional.empty();
    }

    Tile currentTile = tileMap.tileAt(tileX, tileY);
    boolean clearing = targetMapId == null || targetMapId.isBlank();

    Tile updatedTile = clearing
        ? currentTile.withWarpTarget(null)
        : currentTile.withWarpTarget(new WarpTarget(targetMapId.trim(), targetTileX, targetTileY));

    tileMap.setTile(tileX, tileY, updatedTile);
    persistMap(tileMap);

    gameState.emit(new TileUpdatedEvent(
        tileMap.id,
        tileX,
        tileY,
        updatedTile
    ));

    return Optional.of(updatedTile);
  }

  private void persistMap(TileMap tileMap) {
    MapData mapData = mapRepository.findById(tileMap.id).orElseGet(MapData::new);
    TilePalette.EncodedGrid encoded = tilePalette.encodeGrid(tileMap.tiles());

    mapData.setId(tileMap.id);
    mapData.setTileSize(TileMap.TILE_SIZE);
    tileMap.getWorldCoordinate().ifPresent(mapData::setWorldCoordinate);
    mapData.setNeighbors(new EnumMap<>(tileMap.neighbors()));
    mapData.setRows(encoded.rows());
    mapData.setPalette(encoded.localPalette().isEmpty() ? null : encoded.localPalette());
    mapData.setWarps(WarpData.extractWarps(tileMap.tiles()));

    mapRepository.save(mapData);
  }
}
