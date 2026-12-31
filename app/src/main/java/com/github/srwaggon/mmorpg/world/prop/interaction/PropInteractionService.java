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
        behaviorOf(
            prop -> prop.definition().harvestableProfile() != null,
            (gs, actor, prop, nowMs) -> harvestHandler.harvest(gs, actor, prop, nowMs)
        ),
        behaviorOf(
            prop -> prop.definition().destructibleProfile() != null,
            (gs, actor, prop, nowMs) -> destructibleHandler.damage(gs, actor, prop, 1, nowMs)
        ),
        behaviorOf(
            prop -> prop.definition().containerProfile() != null,
            (gs, actor, prop, nowMs) -> sessionService.openContainer(actor, prop)
        ),
        behaviorOf(
            prop -> prop.definition().stationProfile() != null,
            (gs, actor, prop, nowMs) -> sessionService.activateStation(actor, prop)
        ),
        behaviorOf(
            prop -> prop.definition().signProfile() != null || prop.customText().isPresent(),
            (gs, actor, prop, nowMs) -> readSign(chatService, gs, actor, prop)
        )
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


  private static boolean readSign(ChatService chatService, GameState gameState, Actor actor, Prop prop) {
    SignProfile signProfile = prop.definition().signProfile();
    List<String> lines = prop.customText()
        .map(List::of)
        .orElseGet(() -> signProfile != null ? signProfile.lines() : List.of());

    for (String line : lines) {
      chatService.sendSystemToActor(gameState, actor, "[" + prop.definition().displayName() + "] " + line);
    }
    return !lines.isEmpty();
  }

  private static PropInteractionBehavior behaviorOf(
      java.util.function.Predicate<Prop> predicate,
      QuadInteractionFunction fn
  ) {
    return new PropInteractionBehavior() {
      @Override
      public boolean supports(Prop prop) {
        return predicate.test(prop);
      }

      @Override
      public boolean interact(GameState gameState, Actor actor, Prop prop, long nowMs) {
        return fn.apply(gameState, actor, prop, nowMs);
      }
    };
  }

  @FunctionalInterface
  private interface QuadInteractionFunction {
    boolean apply(GameState gameState, Actor actor, Prop prop, long nowMs);
  }
}
