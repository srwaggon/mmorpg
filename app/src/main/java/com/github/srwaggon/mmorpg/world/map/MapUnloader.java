package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MapUnloader {

  private final List<MapLifecycleListener> lifecycleListeners;
  private final long idleTimeoutMs;

  public MapUnloader(
      List<MapLifecycleListener> lifecycleListeners,
      long idleTimeoutMs
  ) {
    this.lifecycleListeners = lifecycleListeners == null ? List.of() : List.copyOf(lifecycleListeners);
    this.idleTimeoutMs = idleTimeoutMs;
  }

  public void unloadIdleMaps(GameState gameState, long nowMs) {
    Set<String> occupiedMapIds = gameState.actors().stream()
        .filter(Actor::isPlayerActor)
        .map(actor -> actor.mapId)
        .collect(Collectors.toSet());

    for (String mapId : List.copyOf(gameState.mapIds())) {
      gameState.getMap(mapId).ifPresent(tileMap -> {
        if (occupiedMapIds.contains(mapId)) {
          tileMap.markPlayerActivity(nowMs);
        } else if (nowMs - tileMap.getLastPlayerActivityMs() >= idleTimeoutMs) {
          unloadMap(gameState, mapId);
        }
      });
    }
  }

  private void unloadMap(GameState gameState, String mapId) {
    if (hasPlayersOnMap(gameState, mapId)) {
      return;
    }

    gameState.getMap(mapId).ifPresent(tileMap ->
        lifecycleListeners.forEach(listener -> listener.onMapUnloading(tileMap))
    );
    gameState.removeMap(mapId);
    gameState.purgeMapEntities(mapId);
  }


  private boolean hasPlayersOnMap(GameState gameState, String mapId) {
    return gameState.actorsOnMap(mapId).stream().anyMatch(Actor::isPlayerActor);
  }
}
