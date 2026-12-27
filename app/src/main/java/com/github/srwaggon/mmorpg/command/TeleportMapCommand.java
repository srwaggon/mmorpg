package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportDestination;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportService;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.util.List;
import java.util.Optional;

public class TeleportMapCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "tp",
      "Usage: /tp [player] <mapId> | /tp [player] <tileX> <tileY> | /tp [player] <mapId> <tileX> <tileY>",
      "Teleport yourself or another player to a map, tile coordinates, or another player."
  );

  private final TeleportService teleportService;
  private final ChatService chatService;

  public TeleportMapCommand(TeleportService teleportService, ChatService chatService) {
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
    List<String> rawArguments = invocation.arguments();

    if (rawArguments.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    var resolved = TeleportCommandParser.resolveSubject(gameState, sender, rawArguments);
    Actor subject = resolved.subject();
    List<String> args = resolved.remainingArgs();

    if (args.isEmpty() || args.size() > 3) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    if (args.size() == 1) {
      Optional<Actor> destinationPlayer = TeleportCommandParser.findOnlinePlayer(gameState, args.get(0));
      if (destinationPlayer.isPresent()) {
        teleportToPlayer(gameState, sender, subject, destinationPlayer.get());
        return true;
      }
    }

    String targetMapId;
    float targetX;
    float targetY;

    if (args.size() == 1) {
      targetMapId = args.get(0);
      targetX = subject.x;
      targetY = subject.y;
    } else if (args.size() == 2) {
      targetMapId = subject.mapId;
      targetX = TeleportCommandParser.parseTilePixels(args.get(0), subject.width());
      targetY = TeleportCommandParser.parseTilePixels(args.get(1), subject.height());
    } else {
      targetMapId = args.get(0);
      targetX = TeleportCommandParser.parseTilePixels(args.get(1), subject.width());
      targetY = TeleportCommandParser.parseTilePixels(args.get(2), subject.height());
    }

    if (Float.isNaN(targetX) || Float.isNaN(targetY)) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    TeleportDestination destination = new TeleportDestination.ByMapId(targetMapId, targetX, targetY);
    Optional<TileMap> result = teleportService.teleport(gameState, subject, destination);

    if (result.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, "Target '" + targetMapId + "' not found.");
      return true;
    }

    if (subject.id.equals(sender.id)) {
      chatService.sendSystemToActor(gameState, sender, "Teleported to '" + targetMapId + "'.");
    } else {
      chatService.sendSystemToActor(gameState, sender, "Teleported " + subject.name + " to '" + targetMapId + "'.");
      chatService.sendSystemToActor(gameState, subject, "You were teleported to '" + targetMapId + "' by " + sender.name + ".");
    }
    return true;
  }

  private void teleportToPlayer(GameState gameState, Actor sender, Actor subject, Actor destinationPlayer) {
    TeleportDestination destination = new TeleportDestination.ByMapId(
        destinationPlayer.mapId,
        destinationPlayer.x,
        destinationPlayer.y
    );
    teleportService.teleport(gameState, subject, destination);

    if (subject.id.equals(sender.id)) {
      chatService.sendSystemToActor(gameState, sender, "Teleported to " + destinationPlayer.name + ".");
    } else {
      chatService.sendSystemToActor(gameState, sender, "Teleported " + subject.name + " to " + destinationPlayer.name + ".");
      chatService.sendSystemToActor(gameState, subject, "You were teleported to " + destinationPlayer.name + " by " + sender.name + ".");
    }
  }
}
