package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportDestination;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportService;
import com.github.srwaggon.mmorpg.social.ChatService;

public class TeleportSpawnCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "spawn",
      "Usage: /spawn",
      "Teleport to your bind/spawn point."
  );

  private final TeleportService teleportService;
  private final ChatService chatService;

  public TeleportSpawnCommand(TeleportService teleportService, ChatService chatService) {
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
    Actor sender = invocation.sender();
    TeleportDestination destination = new TeleportDestination.ByMapId(
        sender.spawnMapId, sender.spawnX, sender.spawnY
    );
    teleportService.teleport(invocation.gameState(), sender, destination);
    chatService.sendSystemToActor(invocation.gameState(), sender, "Teleported to bind/spawn point.");
    return true;
  }
}
