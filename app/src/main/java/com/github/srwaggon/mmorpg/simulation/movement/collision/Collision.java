package com.github.srwaggon.mmorpg.simulation.movement.collision;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.map.tile.TileMap;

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

  public static void move(GameState gameState, SizedMovable sizedMovable, TileMap tileMap, float deltaX, float deltaY) {
    moveWithShoveDepth(gameState, sizedMovable, tileMap, deltaX, deltaY, 0);
  }

  private static void moveWithShoveDepth(
      GameState gameState,
      SizedMovable sizedMovable,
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
      boolean movedX = stepAxisX(gameState, sizedMovable, tileMap, stepX, shoveDepth);
      boolean movedY = stepAxisY(gameState, sizedMovable, tileMap, stepY, shoveDepth);
      if (!movedX && !movedY) {
        break;
      }
    }
  }

  private static boolean stepAxisX(
      GameState gameState,
      SizedMovable sizedMovable,
      TileMap tileMap,
      float stepX,
      int shoveDepth
  ) {
    if (stepX == 0f) {
      return false;
    }

    float startX = sizedMovable.x();
    float targetX = startX + stepX;

    Set<TileCoordinate> initialSolidTiles = findTileCoordsWithin(tileMap, sizedMovable, Tile::blocksWalking);
    Set<Actor> initiallyOverlappingActors = findOverlappingActorSet(gameState, sizedMovable, sizedMovable);

    // 1. Clamp to nearest newly entered unwalkable tile edge (pixel-snug)
    targetX = clampHorizontalAgainstNewWalls(sizedMovable, tileMap, initialSolidTiles, startX, targetX);

    // 2. Check if a newly contacted actor blocks or gets shoved along X
    Optional<Actor> struckActor = findFirstNewActorOnX(
        gameState, sizedMovable, initiallyOverlappingActors, targetX
    );

    if (struckActor.isPresent()) {
      Actor other = struckActor.get();
      float snappedX = (stepX > 0f)
          ? other.x() - sizedMovable.width()
          : other.x() + other.width();

      // Ensure snapping doesn't push into a new wall
      snappedX = clampHorizontalAgainstNewWalls(sizedMovable, tileMap, initialSolidTiles, startX, snappedX);
      sizedMovable.moveTo(tileMap.id, snappedX, sizedMovable.y());

      if (shoveDepth < MAX_SHOVE_DEPTH) {
        float shoveDeltaX = (targetX - snappedX) * SHOVE_RATIO;
        moveWithShoveDepth(gameState, other, tileMap, shoveDeltaX, 0f, shoveDepth + 1);
      }
      return sizedMovable.x() != startX;
    }

    sizedMovable.moveTo(tileMap.id, targetX, sizedMovable.y());
    return sizedMovable.x() != startX;
  }

  private static boolean stepAxisY(
      GameState gameState,
      SizedMovable sizedMovable,
      TileMap tileMap,
      float stepY,
      int shoveDepth
  ) {
    if (stepY == 0f) {
      return false;
    }

    float startY = sizedMovable.y();
    float targetY = startY + stepY;

    Set<TileCoordinate> initialSolidTiles = findTileCoordsWithin(tileMap, sizedMovable, Tile::blocksWalking);
    Set<Actor> initiallyOverlappingActors = findOverlappingActorSet(gameState, sizedMovable, sizedMovable);

    // 1. Clamp to nearest newly entered unwalkable tile edge (pixel-snug)
    targetY = clampVerticalAgainstNewWalls(sizedMovable, tileMap, initialSolidTiles, startY, targetY);

    // 2. Check if a newly contacted actor blocks or gets shoved along Y
    Optional<Actor> struckActor = findFirstNewActorOnY(
        gameState, sizedMovable, initiallyOverlappingActors, targetY
    );

    if (struckActor.isPresent()) {
      Actor other = struckActor.get();
      float snappedY = (stepY > 0f)
          ? other.y() - sizedMovable.height()
          : other.y() + other.height();

      snappedY = clampVerticalAgainstNewWalls(sizedMovable, tileMap, initialSolidTiles, startY, snappedY);
      sizedMovable.moveTo(tileMap.id, sizedMovable.x(), snappedY);

      if (shoveDepth < MAX_SHOVE_DEPTH) {
        float shoveDeltaY = (targetY - snappedY) * SHOVE_RATIO;
        moveWithShoveDepth(gameState, other, tileMap, 0f, shoveDeltaY, shoveDepth + 1);
      }
      return sizedMovable.y() != startY;
    }

    sizedMovable.moveTo(tileMap.id, sizedMovable.x(), targetY);
    return sizedMovable.y() != startY;
  }

  private static float clampHorizontalAgainstNewWalls(
      Sized sized,
      TileMap tileMap,
      Set<TileCoordinate> allowedInitialTiles,
      float startX,
      float candidateX
  ) {
    Sized probe = new SimpleSizedMovable(
        sized.mapId(), candidateX, sized.y(), sized.width(), sized.height()
    );
    Set<TileCoordinate> candidateTiles = findTileCoordsWithin(tileMap, probe, Tile::blocksWalking);

    float clampedX = candidateX;
    for (TileCoordinate tile : candidateTiles) {
      if (allowedInitialTiles.contains(tile)) {
        continue;
      }
      float tileLeft = tile.tileX() * TileMap.TILE_SIZE;
      float tileRight = tileLeft + TileMap.TILE_SIZE;

      if (candidateX > startX) {
        clampedX = Math.min(clampedX, tileLeft - sized.width());
      } else if (candidateX < startX) {
        clampedX = Math.max(clampedX, tileRight);
      }
    }
    return clampedX;
  }

  private static float clampVerticalAgainstNewWalls(
      Sized sized,
      TileMap tileMap,
      Set<TileCoordinate> allowedInitialTiles,
      float startY,
      float candidateY
  ) {
    Sized probe = new SimpleSizedMovable(
        sized.mapId(), sized.x(), candidateY, sized.width(), sized.height()
    );
    Set<TileCoordinate> candidateTiles = findTileCoordsWithin(tileMap, probe, Tile::blocksWalking);

    float clampedY = candidateY;
    for (TileCoordinate tile : candidateTiles) {
      if (allowedInitialTiles.contains(tile)) {
        continue;
      }
      float tileTop = tile.tileY() * TileMap.TILE_SIZE;
      float tileBottom = tileTop + TileMap.TILE_SIZE;

      if (candidateY > startY) {
        clampedY = Math.min(clampedY, tileTop - sized.height());
      } else if (candidateY < startY) {
        clampedY = Math.max(clampedY, tileBottom);
      }
    }
    return clampedY;
  }

  private static Optional<Actor> findFirstNewActorOnX(
      GameState gameState,
      Sized sized,
      Set<Actor> ignoredOverlappingActors,
      float candidateX
  ) {
    Sized probe = new SimpleSizedMovable(
        sized.mapId(), candidateX, sized.y(), sized.width(), sized.height()
    );
    boolean movingRight = candidateX > sized.x();

    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .filter(actor -> actor != sized)
        .filter(actor -> !ignoredOverlappingActors.contains(actor))
        .filter(probe::overlaps)
        .min((first, second) -> movingRight
            ? Float.compare(first.x(), second.x())
            : Float.compare(second.x(), first.x()));
  }

  private static Optional<Actor> findFirstNewActorOnY(
      GameState gameState,
      Sized sized,
      Set<Actor> ignoredOverlappingActors,
      float candidateY
  ) {
    Sized probe = new SimpleSizedMovable(
        sized.mapId(), sized.x(), candidateY, sized.width(), sized.height()
    );
    boolean movingDown = candidateY > sized.y();

    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .filter(actor -> actor != sized)
        .filter(actor -> !ignoredOverlappingActors.contains(actor))
        .filter(probe::overlaps)
        .min((first, second) -> movingDown
            ? Float.compare(first.y(), second.y())
            : Float.compare(second.y(), first.y()));
  }

  public static boolean isBlockedAt(GameState gameState, TileMap tileMap, Sized sized) {
    if (tileMap == null) {
      return true;
    }
    boolean outOfBounds = isOutOfBounds(tileMap, sized);

    return outOfBounds
        || collidesWithTile(tileMap, sized, Tile::blocksWalking)
        || !findOverlappingActorSet(gameState, sized, sized).isEmpty();
  }

  private static boolean isOutOfBounds(TileMap tileMap, Sized body) {
    return body.x() < 0f
        || body.y() < 0f
        || body.x() + body.width() > tileMap.widthPixels()
        || body.y() + body.height() > tileMap.heightPixels();
  }

  public static boolean collidesWithTile(TileMap tileMap, Sized sized, Predicate<Tile> predicate) {
    return !findTileCoordsWithin(tileMap, sized, predicate).isEmpty();
  }

  public static List<Actor> findOverlappingActors(GameState gameState, Sized probe) {
    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .filter(actor -> actor != probe)
        .filter(probe::overlaps)
        .toList();
  }

  private static Set<Actor> findOverlappingActorSet(GameState gameState, Sized probe, Sized self) {
    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .filter(actor -> actor != self)
        .filter(probe::overlaps)
        .collect(Collectors.toSet());
  }

  private static Set<TileCoordinate> findTileCoordsWithin(TileMap tileMap, Sized sized, Predicate<Tile> predicate) {
    float x = sized.x();
    float y = sized.y();
    float width = sized.width();
    float height = sized.height();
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
