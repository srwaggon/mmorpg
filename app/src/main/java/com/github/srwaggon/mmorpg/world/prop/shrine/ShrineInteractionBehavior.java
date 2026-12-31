package com.github.srwaggon.mmorpg.world.prop.shrine;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionBehavior;

import java.util.Objects;

public class ShrineInteractionBehavior implements PropInteractionBehavior {

  private final ChatService chatService;

  public ShrineInteractionBehavior(ChatService chatService) {
    this.chatService = Objects.requireNonNull(chatService);
  }

  @Override
  public boolean supports(Prop prop) {
    return prop.definition().shrineProfile() != null;
  }

  @Override
  public boolean interact(GameState gameState, Actor actor, Prop prop, long nowMs) {
    ShrineProfile shrine = prop.definition().shrineProfile();
    if (shrine == null || !prop.isActive()) {
      return false;
    }

    if (!prop.isShrineReady(nowMs)) {
      long secondsLeft = Math.max(1L, (prop.remainingShrineCooldownMs(nowMs) + 999L) / 1000L);
      chatService.sendSystemToActor(
          gameState,
          actor,
          "[" + prop.definition().displayName() + "] Recharging (" + secondsLeft + "s remaining)."
      );
      return true;
    }

    if (actor.hitPoints >= actor.hitPointsMaximum) {
      chatService.sendSystemToActor(
          gameState,
          actor,
          "[" + prop.definition().displayName() + "] You are already at full health."
      );
      return true;
    }

    int beforeHp = actor.hitPoints;
    int healedHp = shrine.healsToFull()
        ? actor.hitPointsMaximum
        : Math.min(actor.hitPointsMaximum, actor.hitPoints + shrine.healAmount());
    actor.hitPoints = healedHp;
    int restored = healedHp - beforeHp;

    prop.triggerShrineCooldown(nowMs);

    String message = (shrine.activationMessage() != null && !shrine.activationMessage().isBlank())
        ? shrine.activationMessage()
        : "Restored " + restored + " HP.";
    chatService.sendSystemToActor(
        gameState,
        actor,
        "[" + prop.definition().displayName() + "] " + message
    );
    return true;
  }
}
