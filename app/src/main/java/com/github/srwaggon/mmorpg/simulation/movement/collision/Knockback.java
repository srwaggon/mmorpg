package com.github.srwaggon.mmorpg.simulation.movement.collision;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

public class Knockback {
  private static final float KNOCKBACK_PX = 14f;

  public static void apply(Actor actor, CardinalDirection direction, GameState gameState) {
    float deltaX = (float) Math.cos(direction.angleRadians) * KNOCKBACK_PX;
    float deltaY = (float) Math.sin(direction.angleRadians) * KNOCKBACK_PX;
    gameState.getMap(actor.mapId).ifPresent(map -> Collision.move(gameState, actor, map, deltaX , deltaY));
  }
}
