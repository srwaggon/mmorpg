package com.github.srwaggon.mmorpg.simulation;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.Tile;
import com.github.srwaggon.mmorpg.world.TileMap;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class Collision {

  private static final float MAX_STEP_PIXELS = 8f;
  private static final float SHOVE_RATIO = 0.35f;
  private static final float MAX_SHOVE_DEPTH = 1;

  private record TileCoordinate(int tileX, int tileY) {}

  private Collision() {}

  public static void move(GameState gameState, Movable movable, TileMap tileMap, float deltaX, float deltaY) {
    moveWithShoveDepth(gameState, movable, tileMap, deltaX, deltaY, 0);
  }

  private static void moveWithShoveDepth(
      GameState gameState,
      Movable movable,
      TileMap tileMap,
      float deltaX,
      float deltaY,
      int shoveDepth
  ) {
    float maxDelta = Math.max(Math.abs(deltaX), Math.abs(deltaY));
    if (maxDelta <= 0.0001f) {
      return;
    }

    int stepCount = Math.max(1, (int) Math.ceil(maxDelta / MAX_STEP_PIXELS));
    float stepX = deltaX / stepCount;
    float stepY = deltaY / stepCount;

    for (int step = 0; step < stepCount; step++) {
      boolean movedX = stepAxisX(gameState, movable, tileMap, stepX, shoveDepth);
      boolean movedY = stepAxisY(gameState, movable, tileMap, stepY, shoveDepth);
      if (!movedX && !movedY) {
        break;
      }
    }
  }

  private static boolean stepAxisX(
      GameState gameState,
      Movable movable,
      TileMap tileMap,
      float stepX,
      int shoveDepth
  ) {
    if (stepX == 0f) {
      return false;
    }

    float startX = movable.x();
    float targetX = startX + stepX;

    Set<TileCoordinate> initialSolidTiles = findTileCoordsWithin(tileMap, movable, Tile::isUnwalkable);
    Set<Actor> initiallyOverlappingActors = findOverlappingActorSet(gameState, movable, movable);

    // 1. Clamp to nearest newly entered unwalkable tile edge (pixel-snug)
    targetX = clampHorizontalAgainstNewWalls(movable, tileMap, initialSolidTiles, startX, targetX);

    // 2. Check if a newly contacted actor blocks or gets shoved along X
    Optional<Actor> struckActor = findFirstNewActorOnX(
        gameState, movable, initiallyOverlappingActors, targetX
    );

    if (struckActor.isPresent()) {
      Actor other = struckActor.get();
      float snappedX = (stepX > 0f)
          ? other.x() - movable.width()
          : other.x() + other.width();

      // Ensure snapping doesn't push into a new wall
      snappedX = clampHorizontalAgainstNewWalls(movable, tileMap, initialSolidTiles, startX, snappedX);
      movable.moveTo(tileMap.id, snappedX, movable.y());

      if (shoveDepth < MAX_SHOVE_DEPTH) {
        float shoveDeltaX = (targetX - snappedX) * SHOVE_RATIO;
        moveWithShoveDepth(gameState, other, tileMap, shoveDeltaX, 0f, shoveDepth + 1);
      }
      return movable.x() != startX;
    }

    movable.moveTo(tileMap.id, targetX, movable.y());
    return movable.x() != startX;
  }

  private static boolean stepAxisY(
      GameState gameState,
      Movable movable,
      TileMap tileMap,
      float stepY,
      int shoveDepth
  ) {
    if (stepY == 0f) {
      return false;
    }

    float startY = movable.y();
    float targetY = startY + stepY;

    Set<TileCoordinate> initialSolidTiles = findTileCoordsWithin(tileMap, movable, Tile::isUnwalkable);
    Set<Actor> initiallyOverlappingActors = findOverlappingActorSet(gameState, movable, movable);

    // 1. Clamp to nearest newly entered unwalkable tile edge (pixel-snug)
    targetY = clampVerticalAgainstNewWalls(movable, tileMap, initialSolidTiles, startY, targetY);

    // 2. Check if a newly contacted actor blocks or gets shoved along Y
    Optional<Actor> struckActor = findFirstNewActorOnY(
        gameState, movable, initiallyOverlappingActors, targetY
    );

    if (struckActor.isPresent()) {
      Actor other = struckActor.get();
      float snappedY = (stepY > 0f)
          ? other.y() - movable.height()
          : other.y() + other.height();

      snappedY = clampVerticalAgainstNewWalls(movable, tileMap, initialSolidTiles, startY, snappedY);
      movable.moveTo(tileMap.id, movable.x(), snappedY);

      if (shoveDepth < MAX_SHOVE_DEPTH) {
        float shoveDeltaY = (targetY - snappedY) * SHOVE_RATIO;
        moveWithShoveDepth(gameState, other, tileMap, 0f, shoveDeltaY, shoveDepth + 1);
      }
      return movable.y() != startY;
    }

    movable.moveTo(tileMap.id, movable.x(), targetY);
    return movable.y() != startY;
  }

  private static float clampHorizontalAgainstNewWalls(
      Movable movable,
      TileMap tileMap,
      Set<TileCoordinate> allowedInitialTiles,
      float startX,
      float candidateX
  ) {
    Collidable probe = new Collidable.SimpleCollidable(
        movable.mapId(), candidateX, movable.y(), movable.width(), movable.height()
    );
    Set<TileCoordinate> candidateTiles = findTileCoordsWithin(tileMap, probe, Tile::isUnwalkable);

    float clampedX = candidateX;
    for (TileCoordinate tile : candidateTiles) {
      if (allowedInitialTiles.contains(tile)) {
        continue;
      }
      float tileLeft = tile.tileX() * TileMap.TILE_SIZE;
      float tileRight = tileLeft + TileMap.TILE_SIZE;

      if (candidateX > startX) {
        clampedX = Math.min(clampedX, tileLeft - movable.width());
      } else if (candidateX < startX) {
        clampedX = Math.max(clampedX, tileRight);
      }
    }
    return clampedX;
  }

  private static float clampVerticalAgainstNewWalls(
      Movable movable,
      TileMap tileMap,
      Set<TileCoordinate> allowedInitialTiles,
      float startY,
      float candidateY
  ) {
    Collidable probe = new Collidable.SimpleCollidable(
        movable.mapId(), movable.x(), candidateY, movable.width(), movable.height()
    );
    Set<TileCoordinate> candidateTiles = findTileCoordsWithin(tileMap, probe, Tile::isUnwalkable);

    float clampedY = candidateY;
    for (TileCoordinate tile : candidateTiles) {
      if (allowedInitialTiles.contains(tile)) {
        continue;
      }
      float tileTop = tile.tileY() * TileMap.TILE_SIZE;
      float tileBottom = tileTop + TileMap.TILE_SIZE;

      if (candidateY > startY) {
        clampedY = Math.min(clampedY, tileTop - movable.height());
      } else if (candidateY < startY) {
        clampedY = Math.max(clampedY, tileBottom);
      }
    }
    return clampedY;
  }

  private static Optional<Actor> findFirstNewActorOnX(
      GameState gameState,
      Movable movable,
      Set<Actor> ignoredOverlappingActors,
      float candidateX
  ) {
    Collidable probe = new Collidable.SimpleCollidable(
        movable.mapId(), candidateX, movable.y(), movable.width(), movable.height()
    );
    boolean movingRight = candidateX > movable.x();

    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .filter(actor -> actor != movable)
        .filter(actor -> !ignoredOverlappingActors.contains(actor))
        .filter(probe::overlaps)
        .min((first, second) -> movingRight
            ? Float.compare(first.x(), second.x())
            : Float.compare(second.x(), first.x()));
  }

  private static Optional<Actor> findFirstNewActorOnY(
      GameState gameState,
      Movable movable,
      Set<Actor> ignoredOverlappingActors,
      float candidateY
  ) {
    Collidable probe = new Collidable.SimpleCollidable(
        movable.mapId(), movable.x(), candidateY, movable.width(), movable.height()
    );
    boolean movingDown = candidateY > movable.y();

    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .filter(actor -> actor != movable)
        .filter(actor -> !ignoredOverlappingActors.contains(actor))
        .filter(probe::overlaps)
        .min((first, second) -> movingDown
            ? Float.compare(first.y(), second.y())
            : Float.compare(second.y(), first.y()));
  }

  public static boolean isBlockedAt(GameState gameState, TileMap tileMap, Collidable body) {
    if (tileMap == null) {
      return true;
    }
    boolean outOfBounds = isOutOfBounds(tileMap, body);

    return outOfBounds
        || collidesWithTile(tileMap, body, Tile::isUnwalkable)
        || !findOverlappingActorSet(gameState, body, body).isEmpty();
  }

  private static boolean isOutOfBounds(TileMap tileMap, Collidable body) {
    return body.x() < 0f
        || body.y() < 0f
        || body.x() + body.width() > tileMap.widthPixels()
        || body.y() + body.height() > tileMap.heightPixels();
  }

  public static boolean collidesWithTile(TileMap tileMap, Collidable collidable, Predicate<Tile> predicate) {
    return !findTileCoordsWithin(tileMap, collidable, predicate).isEmpty();
  }

  public static List<Actor> findOverlappingActors(GameState gameState, Collidable probe) {
    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .filter(actor -> actor != probe)
        .filter(probe::overlaps)
        .toList();
  }

  private static Set<Actor> findOverlappingActorSet(GameState gameState, Collidable probe, Collidable self) {
    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .filter(actor -> actor != self)
        .filter(probe::overlaps)
        .collect(Collectors.toSet());
  }

  private static Set<TileCoordinate> findTileCoordsWithin(TileMap tileMap, Collidable collidable, Predicate<Tile> predicate) {
    float x = collidable.x();
    float y = collidable.y();
    float width = collidable.width();
    float height = collidable.height();
    return findTileCoordsWithin(tileMap, x, y, width, height, predicate);
  }

  private static Set<TileCoordinate> findTileCoordsWithin(TileMap tileMap, float x, float y, float width, float height, Predicate<Tile> predicate) {
    float right = x + width - 0.01f;
    float bottom = y + height - 0.01f;

    int minTileX = (int) Math.floor(x / TileMap.TILE_SIZE);
    int maxTileX = (int) Math.floor(right / TileMap.TILE_SIZE);
    int minTileY = (int) Math.floor(y / TileMap.TILE_SIZE);
    int maxTileY = (int) Math.floor(bottom / TileMap.TILE_SIZE);

    Set<TileCoordinate> matchingTileCoordinates = new HashSet<>();
    for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
      for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
        if (tileMap.hasProperty(tileX, tileY, predicate)) {
          matchingTileCoordinates.add(new TileCoordinate(tileX, tileY));
        }
      }
    }
    return matchingTileCoordinates;
  }
}
