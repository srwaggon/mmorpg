package com.github.srwaggon.mmorpg.simulation.movement.collision;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

public class Knockback {

  private static final float DEFAULT_KNOCKBACK_PIXELS = 14f;

  public static void apply(Actor actor, CardinalDirection direction, GameState gameState) {
    apply(actor, direction, DEFAULT_KNOCKBACK_PIXELS, gameState);
  }

  public static void apply(
      SizedMovable target,
      CardinalDirection direction,
      float distancePixels,
      GameState gameState
  ) {
    if (target == null || direction == null || distancePixels <= 0f) {
      return;
    }
    float deltaX = (float) Math.cos(direction.angleRadians) * distancePixels;
    float deltaY = (float) Math.sin(direction.angleRadians) * distancePixels;
    applyVector(target, deltaX, deltaY, gameState);
  }

  public static void applyVector(
      SizedMovable target,
      float deltaX,
      float deltaY,
      GameState gameState
  ) {
    if (target == null || (deltaX == 0f && deltaY == 0f)) {
      return;
    }
    gameState.getMap(target.mapId())
        .ifPresent(map -> Collision.move(gameState, target, map, deltaX, deltaY));
  }
}
