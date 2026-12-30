package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.actor.PlayerSessionManager;
import com.github.srwaggon.mmorpg.net.packet.PacketCodec;
import com.github.srwaggon.mmorpg.net.session.JoinErrorPacket;
import com.github.srwaggon.mmorpg.net.session.JoinHandshakeService;
import com.github.srwaggon.mmorpg.net.session.JoinInputPacket;
import com.github.srwaggon.mmorpg.net.session.PlayerSessionRegistry;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import io.javalin.websocket.WsCloseContext;
import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsConnectContext;
import io.javalin.websocket.WsContext;
import io.javalin.websocket.WsErrorContext;
import io.javalin.websocket.WsMessageContext;

public class GameWebSocketHandler {

  private static final String PLAYER_ID_ATTRIBUTE = "playerId";

  private final PlayerSessionManager sessionManager;
  private final PlayerSessionRegistry sessionRegistry;
  private final JoinHandshakeService joinHandshakeService;
  private final PacketCodec packetCodec;

  public GameWebSocketHandler(
      PlayerSessionManager sessionManager,
      PlayerSessionRegistry sessionRegistry,
      JoinHandshakeService joinHandshakeService,
      PacketCodec packetCodec
  ) {
    this.sessionManager = Objects.requireNonNull(sessionManager);
    this.sessionRegistry = Objects.requireNonNull(sessionRegistry);
    this.joinHandshakeService = Objects.requireNonNull(joinHandshakeService);
    this.packetCodec = Objects.requireNonNull(packetCodec);
  }

  public void configure(WsConfig wsConfig) {
    wsConfig.onConnect(this::handleConnect);
    wsConfig.onMessage(this::handleMessage);
    wsConfig.onClose(this::handleClose);
    wsConfig.onError(this::handleError);
  }

  private void handleConnect(WsConnectContext context) {
    System.out.println("Client connected: " + context.sessionId());
  }

  private void handleMessage(WsMessageContext context) {
    packetCodec.decode(context.message()).ifPresent(packet -> {
      if (packet instanceof JoinInputPacket(String rawName)) {
        handleJoin(context, rawName);
        return;
      }

      String playerId = context.attribute(PLAYER_ID_ATTRIBUTE);
      if (playerId != null) {
        sessionManager.enqueueInput(playerId, packet);
      }
    });
  }

  private void handleJoin(WsContext context, String rawName) {
    if (context.attribute(PLAYER_ID_ATTRIBUTE) != null) {
      return;
    }

    switch (sessionManager.join(rawName)) {
      case PlayerSessionManager.JoinResult.Success(var player, var initialMap) -> {
        context.attribute(PLAYER_ID_ATTRIBUTE, player.id);
        sessionRegistry.register(player.id, context);
        joinHandshakeService.sendInitialState(context, player, initialMap);
        context.enableAutomaticPings(15, TimeUnit.SECONDS);
      }
      case PlayerSessionManager.JoinResult.Failure(String reason) ->
          sessionRegistry.sendPacket(context, new JoinErrorPacket(reason));
    }
  }

  private void handleClose(WsCloseContext context) {
    String playerId = context.attribute(PLAYER_ID_ATTRIBUTE);
    if (playerId != null) {
      sessionRegistry.unregister(playerId);
      sessionManager.disconnect(playerId);
    }
    System.out.println("Client disconnected: " + context.sessionId());
  }

  private void handleError(WsErrorContext context) {
    System.err.println("WebSocket error [" + context.sessionId() + "]: " + context.error());
  }
}
