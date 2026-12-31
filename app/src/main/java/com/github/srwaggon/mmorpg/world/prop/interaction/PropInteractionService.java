package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.container.OpenContainerInteractionBehavior;
import com.github.srwaggon.mmorpg.world.prop.destruct.DestructibleInteractionBehavior;
import com.github.srwaggon.mmorpg.world.prop.door.DoorInteractionBehavior;
import com.github.srwaggon.mmorpg.world.prop.harvest.HarvestInteractionBehavior;
import com.github.srwaggon.mmorpg.world.prop.destruct.PropDestructibleHandler;
import com.github.srwaggon.mmorpg.world.prop.harvest.PropHarvestHandler;
import com.github.srwaggon.mmorpg.world.prop.lock.PropLockResolver;
import com.github.srwaggon.mmorpg.world.prop.shrine.ShrineInteractionBehavior;
import com.github.srwaggon.mmorpg.world.prop.sign.SignInteractionBehavior;
import com.github.srwaggon.mmorpg.world.prop.station.StationInteractionBehavior;

import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PropInteractionService {

  private final PropInteractionConstraintEvaluator constraintEvaluator;
  private final List<PropInteractionBehavior> behaviors;
  private final PropLockResolver lockResolver;

  public PropInteractionService(
      PropInteractionConstraintEvaluator constraintEvaluator,
      ChatService chatService,
      PropHarvestHandler harvestHandler,
      PropDestructibleHandler destructibleHandler,
      PropSessionService sessionService,
      PropLockResolver lockResolver
  ) {
    this.constraintEvaluator = Objects.requireNonNull(constraintEvaluator);
    this.lockResolver = lockResolver;
    Objects.requireNonNull(chatService);

    this.behaviors = List.of(
        new DoorInteractionBehavior(chatService),
        new ShrineInteractionBehavior(chatService),
        new HarvestInteractionBehavior(harvestHandler),
        new DestructibleInteractionBehavior(destructibleHandler),
        new OpenContainerInteractionBehavior(sessionService),
        new StationInteractionBehavior(sessionService),
        new SignInteractionBehavior(chatService)
    );
  }

  public boolean tryInteract(GameState gameState, Actor actor, @Nullable String targetPropId, long nowMs) {
    if (actor == null || !actor.isAlive() || actor.mapId == null) {
      return false;
    }

    Optional<TileMap> tileMapOptional = gameState.getMap(actor.mapId);
    if (tileMapOptional.isEmpty()) {
      return false;
    }

    TileMap tileMap = tileMapOptional.get();
    Optional<Prop> candidate = targetPropId != null
        ? findSpecificInteractable(tileMap, actor, targetPropId)
        : findNearestInteractable(tileMap, actor);

    return candidate.filter(prop -> executeInteraction(gameState, actor, prop, nowMs)).isPresent();
  }

  private Optional<Prop> findSpecificInteractable(TileMap tileMap, Actor actor, String targetPropId) {
    return tileMap.findPropById(targetPropId)
        .filter(prop -> constraintEvaluator.canInteract(actor, prop));
  }

  private Optional<Prop> findNearestInteractable(TileMap tileMap, Actor actor) {
    return tileMap.props().stream()
        .filter(prop -> constraintEvaluator.canInteract(actor, prop))
        .min(Comparator.comparingDouble(prop -> constraintEvaluator.distanceToBounds(actor, prop)));
  }

  private boolean executeInteraction(GameState gameState, Actor actor, Prop prop, long nowMs) {
    if (!lockResolver.ensureUnlocked(gameState, actor, prop)) {
      return true;
    }
    for (PropInteractionBehavior behavior : behaviors) {
      if (behavior.supports(prop)) {
        return behavior.interact(gameState, actor, prop, nowMs);
      }
    }
    return false;
  }
}
