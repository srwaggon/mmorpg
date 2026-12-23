package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.Sized;
import com.github.srwaggon.mmorpg.simulation.Positioned;

import java.util.Optional;
import java.util.function.BiConsumer;

public class MapTransitionSystem {

  private static final float EDGE_PADDING_PIXELS = 4f;

  private final MapGenerator mapGenerator;
  private final BiConsumer<String, TileMap> onPlayerMapChanged;

  public MapTransitionSystem(
      MapGenerator mapGenerator,
      BiConsumer<String, TileMap> onPlayerMapChanged
  ) {
    this.mapGenerator = mapGenerator;
    this.onPlayerMapChanged = onPlayerMapChanged;
  }

  public void processTransition(GameState gameState) {
    for (Actor actor : gameState.actors()) {
      if (actor.isAlive()) {
        transitionBody(gameState, actor);
      }
    }
    for (Sized projectile : gameState.projectiles()) {
      transitionBody(gameState, projectile);
    }
  }

  private void transitionBody(GameState gameState, Sized sized) {
    gameState.getMap(sized.mapId()).ifPresent(currentMap ->
        detectExitDirection(sized, currentMap).ifPresent(exitDirection ->
            resolveDestination(gameState, sized, currentMap, exitDirection).ifPresent(destinationMap ->
                transferBody(sized, currentMap, destinationMap, exitDirection))));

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
      Positioned positioned,
      TileMap currentMap,
      CardinalDirection exitDirection
  ) {
    Optional<TileMap> existingNeighbor = currentMap.neighbor(exitDirection)
        .flatMap(gameState::getMap);

    if (existingNeighbor.isPresent()) {
      return existingNeighbor;
    }
    if (positioned.canGenerateMaps()) {
      return Optional.of(mapGenerator.generateMap(gameState, currentMap, exitDirection));
    }
    return Optional.empty();
  }

  private void transferBody(
      Sized sized,
      TileMap originMap,
      TileMap destinationMap,
      CardinalDirection exitDirection
  ) {
    float newX;
    float newY;

    if (exitDirection.isHorizontal()) {
      newX = resolveHorizontalEntryX(destinationMap, exitDirection, sized.width());
      newY = scaleCoordinate(sized.centerY(), originMap.heightPixels(), destinationMap.heightPixels(), sized.height());
    } else {
      newX = scaleCoordinate(sized.centerX(), originMap.widthPixels(), destinationMap.widthPixels(), sized.width());
      newY = resolveVerticalEntryY(destinationMap, exitDirection, sized.height());
    }

    sized.moveTo(destinationMap.id, newX, newY);

    if (sized instanceof Actor actor) {
      onPlayerMapChanged.accept(actor.id, destinationMap);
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
