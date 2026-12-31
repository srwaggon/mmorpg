package com.github.srwaggon.mmorpg.world.prop;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Sized;
import com.github.srwaggon.mmorpg.simulation.time.TickTask;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.container.PropContainerInitializer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PropRespawnSystem implements TickTask {

  private final PropContainerInitializer containerInitializer;

  public PropRespawnSystem(
      PropContainerInitializer containerInitializer
  ) {
    this.containerInitializer = containerInitializer;
  }

  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    for (String mapId : gameState.mapIds()) {
      gameState.getMap(mapId).ifPresent(tileMap -> {
        List<String> expiredIds = new ArrayList<>();
        for (Prop prop : tileMap.props()) {
          if (prop.isExpired(nowMs)) {
            expiredIds.add(prop.id());
            continue;
          }
          prop.tickCooldowns(nowMs);

          if (prop.isReadyToAutoClose(nowMs) && !wouldTrapActorOnRestore(gameState, prop)) {
            prop.closeDoor();
          }

          if (prop.isReadyToRespawn(nowMs) && !wouldTrapActorOnRestore(gameState, prop)) {
            prop.restore();
            containerInitializer.populateInitialItems(prop);
          }
          expiredIds.forEach(tileMap::removePropById);
        }
      });
    }
  }


  private boolean wouldTrapActorOnRestore(GameState gameState, Prop prop) {
    Optional<Sized> activeBounds = prop.activeWalkingCollisionBounds();
    if (activeBounds.isEmpty()) {
      return false;
    }
    Sized bounds = activeBounds.get();
    return gameState.actorsOnMap(prop.mapId()).stream()
        .filter(Actor::isAlive)
        .anyMatch(actor -> actor.overlaps(bounds));
  }
}
