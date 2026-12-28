package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.profile.SignProfile;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PropInteractionService {

  private final PropInteractionConstraintEvaluator constraintEvaluator;
  private final ChatService chatService;
  private final PropHarvestHandler harvestHandler;
  private final PropDestructibleHandler destructibleHandler;
  private final PropSessionService sessionService;

  public PropInteractionService(
      PropInteractionConstraintEvaluator constraintEvaluator,
      ChatService chatService,
      PropHarvestHandler harvestHandler,
      PropDestructibleHandler destructibleHandler,
      PropSessionService sessionService
  ) {
    this.constraintEvaluator = Objects.requireNonNull(constraintEvaluator);
    this.chatService = Objects.requireNonNull(chatService);
    this.harvestHandler = harvestHandler;
    this.destructibleHandler = destructibleHandler;
    this.sessionService = sessionService;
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
    if (prop.definition().harvestableProfile() != null) {
      return harvestHandler.harvest(gameState, actor, prop, nowMs);
    }
    if (prop.definition().destructibleProfile() != null) {
      return destructibleHandler.damage(gameState, actor, prop, 1, nowMs);
    }
    if (prop.definition().containerProfile() != null) {
      return sessionService.openContainer(actor, prop);
    }
    if (prop.definition().stationProfile() != null) {
      return sessionService.activateStation(actor, prop);
    }

    SignProfile signProfile = prop.definition().signProfile();
    if (signProfile != null || prop.customText().isPresent()) {
      List<String> lines = prop.customText()
          .map(List::of)
          .orElseGet(() -> signProfile != null ? signProfile.lines() : List.of());

      for (String line : lines) {
        chatService.sendSystemToActor(gameState, actor, "[" + prop.definition().displayName() + "] " + line);
      }
      return !lines.isEmpty();
    }
    return false;
  }

}
