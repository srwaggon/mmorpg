package com.github.srwaggon.mmorpg.world.prop.lifecycle;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.simulation.time.TickTask;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.profile.TriggerProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PropTriggerSystem implements TickTask {

  private final ChatService chatService;

  public PropTriggerSystem(ChatService chatService) {
    this.chatService = Objects.requireNonNull(chatService);
  }

  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    for (String mapId : gameState.mapIds()) {
      gameState.getMap(mapId).ifPresent(tileMap -> evaluateMapProps(gameState, tileMap, nowMs));
    }
  }

  private void evaluateMapProps(GameState gameState, TileMap tileMap, long nowMs) {
    List<String> propIdsToRemove = new ArrayList<>();
    List<Actor> livingActors = gameState.actorsOnMap(tileMap.id).stream()
        .filter(Actor::isAlive)
        .toList();

    for (Prop prop : tileMap.props()) {
      TriggerProfile trigger = prop.definition().triggerProfile();
      if (trigger == null || !prop.isArmed(nowMs)) {
        continue;
      }

      if (trigger.mode() == TriggerProfile.TriggerMode.PERIODIC_PULSE && !prop.isPulseReady(nowMs)) {
        continue;
      }

      List<Actor> targets = livingActors.stream()
          .filter(actor -> matchesFilter(prop, trigger, actor))
          .filter(actor -> isWithinTriggerRadius(prop, trigger, actor))
          .toList();

      if (trigger.mode() == TriggerProfile.TriggerMode.PERIODIC_PULSE) {
        prop.advancePulse(nowMs);
        if (!targets.isEmpty()) {
          applyEffects(gameState, prop, trigger, targets);
          if (prop.consumeTriggerCharge(nowMs)) {
            propIdsToRemove.add(prop.id());
          }
        }
      } else if (!targets.isEmpty()) {
        // ON_STEP triggers on the first matching actor stepping onto it
        applyEffects(gameState, prop, trigger, List.of(targets.getFirst()));
        if (prop.consumeTriggerCharge(nowMs)) {
          propIdsToRemove.add(prop.id());
        }
      }
    }

    for (String propId : propIdsToRemove) {
      tileMap.removePropById(propId);
    }
  }

  private boolean matchesFilter(Prop prop, TriggerProfile trigger, Actor candidate) {
    String ownerId = prop.ownerActorId().orElse(null);
    boolean isOwner = ownerId != null && ownerId.equals(candidate.id);
    if (trigger.ignoreOwner() && isOwner) {
      return false;
    }

    Actor owner = ownerId != null ? null : null; // Future party/faction lookup hook
    return switch (trigger.targetFilter()) {
      case ANY_ACTOR -> true;
      case ALLIES_ONLY -> candidate.isPlayerActor();
      case HOSTILES_ONLY -> !candidate.isPlayerActor() && !isOwner;
    };
  }

  private boolean isWithinTriggerRadius(Prop prop, TriggerProfile trigger, Actor actor) {
    float radius = trigger.radiusPixels() > 0 ? trigger.radiusPixels() : 14f;
    float dx = actor.centerX() - prop.x();
    float dy = actor.centerY() - prop.y();
    return (dx * dx + dy * dy) <= (radius * radius);
  }

  private void applyEffects(GameState gameState, Prop prop, TriggerProfile trigger, List<Actor> targets) {
    for (Actor target : targets) {
      if (trigger.damageAmount() > 0) {
        target.hitPoints = Math.max(0, target.hitPoints - trigger.damageAmount());
      }
      if (trigger.healAmount() > 0 && target.hitPoints < target.hitPointsMaximum) {
        target.hitPoints = Math.min(target.hitPointsMaximum, target.hitPoints + trigger.healAmount());
      }
      if (trigger.triggerMessage() != null && !trigger.triggerMessage().isBlank() && target.isPlayerActor()) {
        chatService.sendSystemToActor(
            gameState,
            target,
            "[" + prop.definition().displayName() + "] " + trigger.triggerMessage()
        );
      }
    }
  }
}
