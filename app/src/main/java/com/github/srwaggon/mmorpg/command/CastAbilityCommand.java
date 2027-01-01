package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.ability.AbilityCastService;
import com.github.srwaggon.mmorpg.ability.AbilityDefinition;
import com.github.srwaggon.mmorpg.ability.AbilityRegistry;
import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

public class CastAbilityCommand implements ChatCommand {

  private static final float DEFAULT_FORWARD_TARGET_PIXELS = 96f;

  private static final CommandMetadata METADATA = new CommandMetadata(
      "cast",
      "Usage: /cast <abilityId> [forwardPixels]",
      "Invoke an ability in your facing direction for testing."
  );

  private final AbilityRegistry abilityRegistry;
  private final AbilityCastService abilityCastService;
  private final ChatService chatService;
  private final Clock clock;

  public CastAbilityCommand(
      AbilityRegistry abilityRegistry,
      AbilityCastService abilityCastService,
      ChatService chatService,
      Clock clock
  ) {
    this.abilityRegistry = abilityRegistry;
    this.abilityCastService = abilityCastService;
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

    if (args.isEmpty() || args.size() > 2) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    String abilityId = args.get(0);
    Optional<AbilityDefinition> abilityOptional = abilityRegistry.findById(abilityId);
    if (abilityOptional.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, "Unknown ability '" + abilityId + "'.");
      return true;
    }

    float forwardDistance = DEFAULT_FORWARD_TARGET_PIXELS;
    if (args.size() == 2) {
      try {
        forwardDistance = Float.parseFloat(args.get(1));
      } catch (NumberFormatException exception) {
        chatService.sendSystemToActor(gameState, sender, "forwardPixels must be a number.");
        return true;
      }
    }

    float targetX = sender.centerX() + sender.facing.stepX * forwardDistance;
    float targetY = sender.centerY() + sender.facing.stepY * forwardDistance;

    boolean castSucceeded = abilityCastService.tryCast(
        gameState,
        sender,
        abilityId,
        sender.facing,
        targetX,
        targetY,
        clock.millis()
    );

    if (!castSucceeded) {
      chatService.sendSystemToActor(gameState, sender, "Ability '" + abilityId + "' is on cooldown or cannot be cast.");
    }
    return true;
  }
}
