package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.WarpTarget;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.map.tile.TileMap;
import com.github.srwaggon.mmorpg.world.map.tile.TilePalette;
import com.github.srwaggon.mmorpg.world.map.tile.TileTemplate;

import java.util.Optional;

import jakarta.annotation.Nullable;

import static com.github.srwaggon.mmorpg.net.Packet.TileUpdatedEvent;

public class MapEditorService {
  private final MapService mapService;
  private final TilePalette tilePalette;

  public MapEditorService(
      MapService mapService,
      TilePalette tilePalette
  ) {
    this.mapService = mapService;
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
    mapService.save(tileMap);

    gameState.emit(new TileUpdatedEvent(mapId, tileX, tileY, newTile));
  }

  public Optional<Tile> setTileProperties(
      GameState gameState,
      String mapId,
      int tileX,
      int tileY,
      @Nullable String spriteId,
      @Nullable Boolean blocksWalking,
      @Nullable Boolean blocksFlying
  ) {
    Optional<TileMap> mapOptional = gameState.getMap(mapId);
    if(mapOptional.isEmpty()) {
      return Optional.empty();
    }

    TileMap tileMap = mapOptional.get();
    if (tileMap.outOfBounds(tileX, tileY)) {
      return Optional.empty();
    }

    Tile updatedTile = tileMap.tileAt(tileX, tileY);
    if (spriteId != null) {
      updatedTile = updatedTile.withSpriteId(spriteId.isBlank() ? null : spriteId.trim());
    }
    if (blocksWalking != null) {
      updatedTile = updatedTile.withBlocksWalking(blocksWalking);
    }
    if (blocksFlying != null) {
      updatedTile = updatedTile.withBlocksFlying(blocksFlying);
    }

    tileMap.setTile(tileX, tileY, updatedTile);
    mapService.save(tileMap);

    gameState.emit(new TileUpdatedEvent(mapId, tileX, tileY, updatedTile));
    return Optional.of(updatedTile);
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
    mapService.save(tileMap);

    gameState.emit(new TileUpdatedEvent(
        tileMap.id,
        tileX,
        tileY,
        updatedTile
    ));

    return Optional.of(updatedTile);
  }

}
