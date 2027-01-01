package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.prop.PropDefinition;
import com.github.srwaggon.mmorpg.prop.PropPlacementService;
import com.github.srwaggon.mmorpg.prop.PropRegistry;
import com.github.srwaggon.mmorpg.world.GameState;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

public class SpawnPropCommand implements ChatCommand {

  private static final float PLACEMENT_DISTANCE_PIXELS = 32f;

  private static final CommandMetadata METADATA = new CommandMetadata(
      "spawnprop",
      "Usage: /spawnprop <propDefinitionId> [ttlMs]",
      "Instantiate a prop in front of you (ephemeral if ttlMs is provided)."
  );

  private final PropRegistry propRegistry;
  private final PropPlacementService propPlacementService;
  private final ChatService chatService;
  private final Clock clock;

  public SpawnPropCommand(
      PropRegistry propRegistry,
      PropPlacementService propPlacementService,
      ChatService chatService,
      Clock clock
  ) {
    this.propRegistry = propRegistry;
    this.propPlacementService = propPlacementService;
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

    String propDefinitionId = args.get(0);
    Optional<PropDefinition> definitionOptional = propRegistry.findById(propDefinitionId);
    if (definitionOptional.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, "Unknown prop '" + propDefinitionId + "'.");
      return true;
    }

    Long ttlMs = null;
    if (args.size() == 2) {
      try {
        long parsedTtl = Long.parseLong(args.get(1));
        if (parsedTtl <= 0L) {
          chatService.sendSystemToActor(gameState, sender, "ttlMs must be a positive integer.");
          return true;
        }
        ttlMs = parsedTtl;
      } catch (NumberFormatException exception) {
        chatService.sendSystemToActor(gameState, sender, "ttlMs must be a positive integer.");
        return true;
      }
    }

    boolean ephemeral = ttlMs != null;
    PropPlacementService.PlacementRequest request = new PropPlacementService.PlacementRequest(
        propDefinitionId,
        sender.id,
        ephemeral,
        ttlMs,
        0,
        false,
        false,
        false
    );

    PropPlacementService.PlacementResult result = propPlacementService.tryPlaceInFrontOf(
        gameState,
        sender,
        PLACEMENT_DISTANCE_PIXELS,
        request,
        clock.millis()
    );

    switch (result) {
      case PropPlacementService.PlacementResult.Placed placed ->
          chatService.sendSystemToActor(
              gameState,
              sender,
              "Spawned prop '" + placed.prop().definition().displayName() + "' (" + placed.prop().id() + ")."
          );
      case PropPlacementService.PlacementResult.Rejected rejected ->
          chatService.sendSystemToActor(gameState, sender, "Failed to spawn prop: " + rejected.reason());
    }
    return true;
  }
}
