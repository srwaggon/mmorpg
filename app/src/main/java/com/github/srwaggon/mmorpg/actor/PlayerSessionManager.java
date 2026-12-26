package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.actor.controller.SocketInputController;
import com.github.srwaggon.mmorpg.actor.controller.packet.PacketDispatcher;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.time.Clock;
import java.util.Optional;

public class PlayerSessionManager {

  private final GameState gameState;
  private final PlayerService playerService;
  private final ChatService chatService;
  private final PacketDispatcher packetDispatcher;
  private final Clock clock;

  public PlayerSessionManager(
      GameState gameState,
      PlayerService playerService,
      ChatService chatService,
      PacketDispatcher packetDispatcher,
      Clock clock
  ) {
    this.gameState = gameState;
    this.playerService = playerService;
    this.chatService = chatService;
    this.packetDispatcher = packetDispatcher;
    this.clock = clock;
  }

  public JoinResult join(String rawName) {
    String cleanName = rawName == null ? "" : rawName.trim();
    if (!cleanName.matches("[a-zA-Z0-9]{2,16}")) {
      return new JoinResult.Failure("Name must be 2-16 letters and numbers.");
    }

    String playerId = cleanName.toLowerCase();
    if (gameState.findActor(playerId).isPresent()) {
      return new JoinResult.Failure("That character is already online.");
    }

    SocketInputController controller = new SocketInputController(packetDispatcher);
    Actor player = playerService.loadOrCreatePlayer(gameState, playerId, cleanName, controller);

    TileMap targetMap = gameState.getOrLoadMap(player.mapId)
        .orElseGet(() -> {
          player.respawn();
          return gameState.getOrLoadMap(player.mapId).orElseThrow();
        });

    targetMap.markPlayerActivity(clock.millis());
    gameState.addActor(player);
    chatService.broadcastSystem(gameState, cleanName + " entered the world.");
    return new JoinResult.Success(player, targetMap);
  }

  public void enqueueInput(String playerId, Packet packet) {
    gameState.findActor(playerId).ifPresent(actor -> {
      if (actor.controller instanceof SocketInputController socketController) {
        socketController.enqueue(packet);
      }
    });
  }

  public void disconnect(String playerId) {
    Optional<Actor> actorOptional = gameState.findActor(playerId);
    actorOptional.ifPresent(actor -> {
      playerService.saveActor(actor);
      gameState.removeActor(playerId);
      chatService.broadcastSystem(gameState, actor.name + " left the world.");
    });
  }

  public sealed interface JoinResult {

    record Success(Actor player, TileMap initialMap) implements JoinResult {}

    record Failure(String reason) implements JoinResult {}

  }
}
