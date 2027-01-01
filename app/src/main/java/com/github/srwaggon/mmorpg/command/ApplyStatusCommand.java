package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.effect.Effect;
import com.github.srwaggon.mmorpg.effect.EffectApplier;
import com.github.srwaggon.mmorpg.effect.StatusEffectDefinition;
import com.github.srwaggon.mmorpg.effect.StatusEffectRegistry;
import com.github.srwaggon.mmorpg.world.GameState;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

public class ApplyStatusCommand implements ChatCommand {

  private static final long DEFAULT_DURATION_MS = 5000L;

  private static final CommandMetadata METADATA = new CommandMetadata(
      "status",
      "Usage: /status <statusEffectId> [durationMs] [target]",
      "Apply a status effect to yourself or your selected target ('target')."
  );

  private final StatusEffectRegistry statusEffectRegistry;
  private final EffectApplier effectApplier;
  private final ChatService chatService;
  private final Clock clock;

  public ApplyStatusCommand(
      StatusEffectRegistry statusEffectRegistry,
      EffectApplier effectApplier,
      ChatService chatService,
      Clock clock
  ) {
    this.statusEffectRegistry = statusEffectRegistry;
    this.effectApplier = effectApplier;
    this.chatService = chatService;
    this.clock = clock;
  }

  @Override
  public CommandMetadata metadata() {
    return METADATA;
  }

  @Override
  public boolean tryExecute(CommandInvocation invocation) {
    if (!METADATA.matches(invocation.commandName())) {
      return false;
    }

    GameState gameState = invocation.gameState();
    Actor sender = invocation.sender();
    List<String> args = invocation.arguments();

    if (args.isEmpty() || args.size() > 3) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    String statusId = args.get(0);
    Optional<StatusEffectDefinition> statusOpt = statusEffectRegistry.findById(statusId);
    if (statusOpt.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, "Unknown status effect '" + statusId + "'.");
      return true;
    }

    long durationMs = DEFAULT_DURATION_MS;
    boolean targetSelected = false;

    for (int i = 1; i < args.size(); i++) {
      String token = args.get(i);
      if ("target".equalsIgnoreCase(token)) {
        targetSelected = true;
      } else {
        try {
          long parsed = Long.parseLong(token);
          if (parsed <= 0L) {
            chatService.sendSystemToActor(gameState, sender, "durationMs must be a positive integer.");
            return true;
          }
          durationMs = parsed;
        } catch (NumberFormatException exception) {
          chatService.sendSystemToActor(gameState, sender, METADATA.usage());
          return true;
        }
      }
    }

    Actor target = sender;
    if (targetSelected) {
      if (sender.targetActorId == null) {
        chatService.sendSystemToActor(gameState, sender, "No target selected.");
        return true;
      }
      Optional<Actor> targetOpt = gameState.findActor(sender.targetActorId);
      if (targetOpt.isEmpty()) {
        chatService.sendSystemToActor(gameState, sender, "Selected target no longer exists.");
        return true;
      }
      target = targetOpt.get();
    }

    StatusEffectDefinition definition = statusOpt.get();
    Effect.ApplyStatus applyStatus = new Effect.ApplyStatus(definition.id(), definition, durationMs);
    effectApplier.apply(gameState, sender, sender, sender.facing, target, applyStatus, clock.millis());

    chatService.sendSystemToActor(
        gameState,
        sender,
        "Applied status '" + definition.displayName() + "' (" + durationMs + "ms) to " + target.name + "."
    );
    return true;
  }
}
