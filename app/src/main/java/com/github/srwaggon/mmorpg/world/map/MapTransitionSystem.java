package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.combat.Projectile;
import com.github.srwaggon.mmorpg.simulation.movement.Movable;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Sized;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SizedMovable;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.tile.TileMap;

import java.util.Optional;

public class MapTransitionSystem {

  private static final float EDGE_PADDING_PIXELS = 4f;

  private final MapGenerator mapGenerator;

  public MapTransitionSystem(
      MapGenerator mapGenerator
  ) {
    this.mapGenerator = mapGenerator;
  }

  public void processTransition(GameState gameState) {
    for (Actor actor : gameState.actors()) {
      if (actor.isAlive()) {
        transition(gameState, actor);
      }
    }
    for (Projectile projectile : gameState.projectiles()) {
      transition(gameState, projectile);
    }
  }

  private void transition(GameState gameState, SizedMovable sized) {
    gameState.getMap(sized.mapId()).ifPresent(currentMap ->
        detectExitDirection(sized, currentMap).ifPresent(exitDirection ->
            resolveDestination(gameState, sized, currentMap, exitDirection).ifPresent(destinationMap ->
                transfer(gameState, sized, currentMap, destinationMap, exitDirection))));
  }

  private Optional<CardinalDirection> detectExitDirection(Sized sized, TileMap map) {
    if (sized.centerX() < 0f) {
      return Optional.of(CardinalDirection.LEFT);
    }
    if (sized.centerX() > map.widthPixels()) {
      return Optional.of(CardinalDirection.RIGHT);
    }
    if (sized.centerY() < 0f) {
      return Optional.of(CardinalDirection.UP);
    }
    if (sized.centerY() > map.heightPixels()) {
      return Optional.of(CardinalDirection.DOWN);
    }
    return Optional.empty();
  }

  private Optional<TileMap> resolveDestination(
      GameState gameState,
      Movable movable,
      TileMap currentMap,
      CardinalDirection exitDirection
  ) {
    Optional<String> neighborId = currentMap.neighbor(exitDirection);
    Optional<TileMap> existingNeighbor = neighborId.flatMap(gameState::getMap);

    if (existingNeighbor.isPresent()) {
      return existingNeighbor;
    }

    if (neighborId.isPresent()) {
      return gameState.getOrLoadMap(neighborId.get());
    }

    if (movable.canGenerateMaps()) {
      return Optional.of(mapGenerator.generateMap(gameState, currentMap, exitDirection));
    }
    return Optional.empty();
  }

  private void transfer(
      GameState gameState,
      SizedMovable sizedMovable,
      TileMap originMap,
      TileMap destinationMap,
      CardinalDirection exitDirection
  ) {
    float newX;
    float newY;

    if (exitDirection.isHorizontal()) {
      newX = resolveHorizontalEntryX(destinationMap, exitDirection, sizedMovable.width());
      newY = scaleCoordinate(sizedMovable.centerY(), originMap.heightPixels(), destinationMap.heightPixels(), sizedMovable.height());
    } else {
      newX = scaleCoordinate(sizedMovable.centerX(), originMap.widthPixels(), destinationMap.widthPixels(), sizedMovable.width());
      newY = resolveVerticalEntryY(destinationMap, exitDirection, sizedMovable.height());
    }

    sizedMovable.moveTo(destinationMap.id, newX, newY);

    if (sizedMovable instanceof Actor actor) {
      gameState.emitMapChange(new PlayerMapChangedEvent(actor.id, destinationMap));
    }
  }

  private float resolveHorizontalEntryX(TileMap destinationMap, CardinalDirection exitDirection, float width) {
    return (exitDirection == CardinalDirection.RIGHT)
        ? EDGE_PADDING_PIXELS
        : destinationMap.widthPixels() - width - EDGE_PADDING_PIXELS;
  }

  private float resolveVerticalEntryY(TileMap destinationMap, CardinalDirection exitDirection, float height) {
    return (exitDirection == CardinalDirection.DOWN)
        ? EDGE_PADDING_PIXELS
        : destinationMap.heightPixels() - height - EDGE_PADDING_PIXELS;

  }

  private float scaleCoordinate(float originCenter, float originSpan, float destinationSpan, float size) {
    float ratio = Math.clamp(originCenter / originSpan, 0f, 1f);
    float destinationTopLeft = (ratio * destinationSpan) - (size / 2f);
    float maxValidPosition = Math.max(EDGE_PADDING_PIXELS, destinationSpan - size - EDGE_PADDING_PIXELS);
    return Math.clamp(destinationTopLeft, EDGE_PADDING_PIXELS, maxValidPosition);
  }

}
