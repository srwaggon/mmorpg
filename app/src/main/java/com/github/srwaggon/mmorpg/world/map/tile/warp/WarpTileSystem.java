package com.github.srwaggon.mmorpg.world.map.tile.warp;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportDestination;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;

public class WarpTileSystem {

  private final TeleportService teleportService;

  public WarpTileSystem(TeleportService teleportService) {
    this.teleportService = teleportService;
  }

  public void update(GameState gameState) {
    for (Actor actor : gameState.getLivingActors()) {
      gameState.getMap(actor.mapId).ifPresent(tileMap -> checkActorTile(gameState, actor, tileMap));
    }
  }

  private void checkActorTile(GameState gameState, Actor actor, TileMap tileMap) {
    int tileX = (int) Math.floor(actor.centerX() / TileMap.TILE_SIZE);
    int tileY = (int) Math.floor(actor.centerY() / TileMap.TILE_SIZE);
    if (tileMap.outOfBounds(tileX, tileY)) {
      return;
    }

    Tile currentTile = tileMap.tileAt(tileX, tileY);
    if (currentTile.warpTarget() == null) {
      actor.clearWarpCooldownTile();
      return;
    }

    String tileKey = tileMap.id + ":" + tileX + "," + tileY;
    if (tileKey.equals(actor.getLastWarpTileKey())) {
      return;
    }

    WarpTarget warp = currentTile.warpTarget();
    float destX = warp.targetTileX() * TileMap.TILE_SIZE + (TileMap.TILE_SIZE - actor.width()) / 2f;
    float destY = warp.targetTileY() * TileMap.TILE_SIZE + (TileMap.TILE_SIZE - actor.height()) / 2f;

    TeleportDestination destination = resolveDestination(gameState, warp, destX, destY);

    teleportService.teleport(gameState, actor, destination)
        .ifPresent(destMap -> {
          int landedTileX = (int) Math.floor(actor.centerX() / TileMap.TILE_SIZE);
          int landedTileY = (int) Math.floor(actor.centerY() / TileMap.TILE_SIZE);
          actor.setLastWarpTileKey(destMap.id + ":" + landedTileX + "," + landedTileY);
        });
  }

  private TeleportDestination resolveDestination(
      GameState gameState,
      WarpTarget warp,
      float destX,
      float destY
  ) {
    if (warp.worldCoordinate() != null) {
      return new TeleportDestination.ByCoordinate(warp.worldCoordinate(), destX, destY);
    }

    if (gameState.getOrLoadMap(warp.targetMapId()).isPresent()) {
      return new TeleportDestination.ByMapId(warp.targetMapId(), destX, destY);
    }

    return WorldCoordinate.tryParse(warp.targetMapId())
        .<TeleportDestination>map(coordinate -> new TeleportDestination.ByCoordinate(coordinate, destX, destY))
        .orElseGet(() -> new TeleportDestination.ByMapId(warp.targetMapId(), destX, destY));
  }

}
