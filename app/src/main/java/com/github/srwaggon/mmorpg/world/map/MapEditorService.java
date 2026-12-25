package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.WarpTarget;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.map.tile.TileMap;

import java.util.Optional;

import static com.github.srwaggon.mmorpg.net.Packet.TileUpdatedEvent;

public class MapEditorService {
  private final MapService mapService;

  public MapEditorService(
      MapService mapService
  ) {
    this.mapService = mapService;
  }

  public Optional<Tile> setTileProperties(
      GameState gameState,
      String mapId,
      int tileX,
      int tileY,
      String spriteId,
      String foregroundSpriteId, Boolean blocksWalking,
      Boolean blocksFlying
  ) {
    Optional<TileMap> mapOptional = gameState.getMap(mapId);
    if (mapOptional.isEmpty()) {
      return Optional.empty();
    }

    TileMap tileMap = mapOptional.get();
    if (tileMap.outOfBounds(tileX, tileY)) {
      return Optional.empty();
    }

    Tile updatedTile = applyTileUpdates(tileX, tileY, spriteId, foregroundSpriteId, blocksWalking, blocksFlying, tileMap);

    tileMap.setTile(tileX, tileY, updatedTile);
    mapService.save(tileMap);

    gameState.emit(new TileUpdatedEvent(mapId, tileX, tileY, updatedTile));
    return Optional.of(updatedTile);
  }

  private Tile applyTileUpdates(
      int tileX,
      int tileY,
      String spriteId,
      String foregroundSpriteId,
      Boolean blocksWalking,
      Boolean blocksFlying,
      TileMap tileMap
  ) {
    Tile updatedTile = tileMap.tileAt(tileX, tileY);
    if (spriteId != null) {
      updatedTile = updatedTile.withSpriteId(normalizeSpriteId(spriteId));
    }
    if (foregroundSpriteId != null) {
      updatedTile = updatedTile.withForegroundSpriteId(normalizeSpriteId(foregroundSpriteId));
    }
    if (blocksWalking != null) {
      updatedTile = updatedTile.withBlocksWalking(blocksWalking);
    }
    if (blocksFlying != null) {
      updatedTile = updatedTile.withBlocksFlying(blocksFlying);
    }
    return updatedTile;
  }

  private String normalizeSpriteId(String rawSpriteId) {
    return rawSpriteId.isBlank() ? null : rawSpriteId.trim();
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
