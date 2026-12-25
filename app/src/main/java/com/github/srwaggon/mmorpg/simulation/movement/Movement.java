package com.github.srwaggon.mmorpg.simulation.movement;

import com.github.srwaggon.mmorpg.world.GameState;

public class Movement {

  public void apply(GameState gameState, float deltaSeconds) {
    gameState.getLivingActors().forEach(actor ->
        gameState.getMap(actor.mapId).ifPresent(tileMap ->
            actor.movementStyle.move(gameState, actor, tileMap, deltaSeconds)));
  }
}
