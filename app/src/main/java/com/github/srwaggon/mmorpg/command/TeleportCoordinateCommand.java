package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportDestination;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportService;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;

import java.util.List;

public class TeleportCoordinateCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "tpcoord",
      "Usage: /tpcoord [player] <worldX> <worldY>",
      "Teleport yourself or another player to world grid coordinates."
  );

  private static final String USAGE = "Usage: /tpcoord [player] <worldX> <worldY>";

  private final TeleportService teleportService;
  private final ChatService chatService;

  public TeleportCoordinateCommand(TeleportService teleportService, ChatService chatService) {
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

    var resolved = TeleportCommandParser.resolveSubject(gameState, sender, invocation.arguments());
    Actor subject = resolved.subject();
    List<String> args = resolved.remainingArgs();

    if (args.size() != 2) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    int worldX;
    int worldY;
    try {
      worldX = Integer.parseInt(args.get(0));
      worldY = Integer.parseInt(args.get(1));
    } catch (NumberFormatException exception) {
      chatService.sendSystemToActor(gameState, sender, "World coordinates must be whole integers.");
      return true;
    }

    String currentWorldId = gameState.getMap(subject.mapId)
        .flatMap(TileMap::getWorldCoordinate)
        .map(WorldCoordinate::worldId)
        .orElse("overworld");

    WorldCoordinate targetCoordinate = new WorldCoordinate(currentWorldId, worldX, worldY);
    TeleportDestination destination = new TeleportDestination.ByCoordinate(
        targetCoordinate,
        subject.x,
        subject.y,
        true
    );

    teleportService.teleport(gameState, subject, destination).ifPresent(destinationMap -> {
      String coordsLabel = String.format("(%s: %d, %d) [%s]", currentWorldId, worldX, worldY, destinationMap.id);
      if (subject.id.equals(sender.id)) {
        chatService.sendSystemToActor(gameState, sender, "Teleported to " + coordsLabel + ".");
      } else {
        chatService.sendSystemToActor(gameState, sender, "Teleported " + subject.name + " to " + coordsLabel + ".");
        chatService.sendSystemToActor(gameState, subject, "You were teleported to " + coordsLabel + " by " + sender.name + ".");
      }
    });
    return true;
  }
}
