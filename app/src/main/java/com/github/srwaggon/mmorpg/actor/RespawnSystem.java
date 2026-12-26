package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.simulation.movement.TeleportDestination;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportService;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

public class RespawnSystem {

  private final TeleportService teleportService;

  public RespawnSystem(TeleportService teleportService) {
    this.teleportService = teleportService;
  }

  public void update(GameState gameState, long nowMs) {
    for (Actor actor : gameState.actors()) {
      if (actor.isReadyToRespawn(nowMs)) {
        respawnActor(gameState, actor);
      }
    }
  }

  private void respawnActor(GameState gameState, Actor actor) {
    TeleportDestination destination = new TeleportDestination.ByMapId(
        actor.spawnMapId,
        actor.spawnX,
        actor.spawnY
    );

    teleportService.teleport(gameState, actor, destination).ifPresent(ignored -> {
      actor.facing = CardinalDirection.DOWN;
      actor.hitPoints = actor.hitPointsMaximum;
      actor.respawnAtMs = 0L;
      actor.clearTarget();
      actor.clearWarpCooldownTile();
    });
  }
}
