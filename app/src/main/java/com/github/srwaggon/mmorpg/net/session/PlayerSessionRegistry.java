package com.github.srwaggon.mmorpg.net.session;

import com.github.srwaggon.mmorpg.net.packet.PacketCodec;
import com.github.srwaggon.mmorpg.net.packet.Packet;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

import io.javalin.websocket.WsContext;

public class PlayerSessionRegistry {

  private final Map<String, WsContext> sessionsByPlayerId = new ConcurrentHashMap<>();
  private final PacketCodec packetCodec;

  public PlayerSessionRegistry(PacketCodec packetCodec) {
    this.packetCodec = packetCodec;
  }

  public void register(String playerId, WsContext context) {
    sessionsByPlayerId.put(playerId, context);
  }

  public void unregister(String playerId) {
    sessionsByPlayerId.remove(playerId);
  }

  public void sendPacket(String playerId, Packet packet) {
    if (playerId == null || packet == null) {
      return;
    }
    WsContext session = sessionsByPlayerId.get(playerId);
    if (session != null && session.session.isOpen()) {
      sendPacket(session, packet);
    }
  }

  public void sendPacket(WsContext session, Packet packet) {
    if (session == null || packet == null || !session.session.isOpen()) {
      return;
    }
    packetCodec.encode(packet).ifPresent(json -> {
      if (session.session.isOpen()) {
        session.send(json);
      }
    });
  }

  public void sendRawJson(String playerId, String json) {
    if (playerId == null || json == null) {
      return;
    }
    WsContext session = sessionsByPlayerId.get(playerId);
    if (session != null && session.session.isOpen()) {
      session.send(json);
    }
  }

  public void forEachOpenSession(BiConsumer<String, WsContext> consumer) {
    sessionsByPlayerId.forEach((playerId, session) -> {
      if (session.session.isOpen()) {
        consumer.accept(playerId, session);
      }
    });
  }

  public Optional<WsContext> findSession(String playerId) {
    return Optional.ofNullable(sessionsByPlayerId.get(playerId));
  }
}
