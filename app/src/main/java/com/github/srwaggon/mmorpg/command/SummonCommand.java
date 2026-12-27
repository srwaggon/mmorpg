package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportDestination;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportService;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Optional;

public class SummonCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "summon",
      "Usage: /summon <player>",
      "Teleport an online player to your current location."
  );

  private final TeleportService teleportService;
  private final ChatService chatService;

  public SummonCommand(TeleportService teleportService, ChatService chatService) {
    this.teleportService = teleportService;
    this.chatService = chatService;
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

    if (invocation.arguments().size() != 1) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    Optional<Actor> targetOptional = TeleportCommandParser.findOnlinePlayer(gameState, invocation.arguments().get(0));
    if (targetOptional.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, "Player '" + invocation.arguments().get(0) + "' is not online.");
      return true;
    }

    Actor target = targetOptional.get();
    TeleportDestination destination = new TeleportDestination.ByMapId(sender.mapId, sender.x, sender.y);
    teleportService.teleport(gameState, target, destination);

    chatService.sendSystemToActor(gameState, sender, "Summoned " + target.name + ".");
    chatService.sendSystemToActor(gameState, target, "You were summoned by " + sender.name + ".");
    return true;
  }
}
