package com.github.srwaggon.mmorpg.world.prop.lifecycle;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.time.TickTask;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionConstraintEvaluator;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionService;

import java.util.Objects;
import java.util.Optional;

public class PropSessionSystem implements TickTask {

  private final PropInteractionConstraintEvaluator constraintEvaluator;
  private final PropSessionService sessionService;

  public PropSessionSystem(
      PropInteractionConstraintEvaluator constraintEvaluator,
      PropSessionService sessionService
  ) {
    this.constraintEvaluator = Objects.requireNonNull(constraintEvaluator);
    this.sessionService = Objects.requireNonNull(sessionService);
  }

  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    for (Actor actor : gameState.actors()) {
      if (!actor.isPlayerActor()) {
        continue;
      }
      if (actor.openContainerPropId != null && !isSessionStillValid(gameState, actor, actor.openContainerPropId)) {
        sessionService.closeContainer(actor);
      }
      if (actor.activeStationPropId != null && !isSessionStillValid(gameState, actor, actor.activeStationPropId)) {
        sessionService.clearStation(actor);
      }
    }
  }

  private boolean isSessionStillValid(GameState gameState, Actor actor, String propId) {
    if (!actor.isAlive() || actor.mapId == null) {
      return false;
    }
    Optional<TileMap> mapOptional = gameState.getMap(actor.mapId);
    if (mapOptional.isEmpty()) {
      return false;
    }
    Optional<Prop> propOptional = mapOptional.get().findPropById(propId);
    return propOptional.isPresent() && constraintEvaluator.canInteract(actor, propOptional.get());
  }
}
