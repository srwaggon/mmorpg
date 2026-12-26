package com.github.srwaggon.mmorpg.simulation.movement;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.MapGenerator;
import com.github.srwaggon.mmorpg.world.map.PlayerMapChangedEvent;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.time.Clock;
import java.util.Optional;

public class TeleportService {

  private static final float EDGE_PADDING_PIXELS = 4f;

  private final MapGenerator mapGenerator;
  private final Clock clock;

  public TeleportService(
      MapGenerator mapGenerator,
      Clock clock
  ) {
    this.mapGenerator = mapGenerator;
    this.clock = clock;
  }

  public Optional<TileMap> teleport(GameState gameState, Actor actor, TeleportDestination destination) {
    if (actor == null || destination == null) {
      return Optional.empty();
    }

    Optional<TileMap> resolvedMap = resolveMap(gameState, destination);
    if (resolvedMap.isEmpty()) {
      return Optional.empty();
    }

    TileMap destinationMap = resolvedMap.get();
    float safeX = clampAxis(destination.targetX(), destinationMap.widthPixels(), actor.width());
    float safeY = clampAxis(destination.targetY(), destinationMap.heightPixels(), actor.height());

    String previousMapId = actor.mapId;
    actor.moveTo(destinationMap.id, safeX, safeY);
    actor.velocityX = 0f;
    actor.velocityY = 0f;

    if (actor.isPlayerActor()) {
      destinationMap.markPlayerActivity(clock.millis());
      if (!destinationMap.id.equals(previousMapId)) {
        gameState.emitMapChange(new PlayerMapChangedEvent(actor.id, destinationMap));
      }
    }

    return Optional.of(destinationMap);
  }

  private Optional<TileMap> resolveMap(GameState gameState, TeleportDestination destination) {
    return switch (destination) {
      case TeleportDestination.ByMapId byMapId -> gameState.getOrLoadMap(byMapId.mapId());
      case TeleportDestination.ByCoordinate byCoord -> byCoord.allowMapGeneration()
          ? Optional.of(mapGenerator.getOrGenerateAt(gameState, byCoord.coordinate()))
          : gameState.findMapAt(byCoord.coordinate())
              .or(() -> mapGenerator.resolveExistingAt(gameState, byCoord.coordinate()));
    };
  }

  private float clampAxis(float desired, float mapSpanPixels, float actorSizePixels) {
    float maxValid = Math.max(EDGE_PADDING_PIXELS, mapSpanPixels - actorSizePixels - EDGE_PADDING_PIXELS);
    return Math.clamp(desired, EDGE_PADDING_PIXELS, maxValid);
  }
}
