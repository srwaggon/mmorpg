package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.net.packet.PacketCodec;
import com.github.srwaggon.mmorpg.net.session.PlayerSessionRegistry;
import com.github.srwaggon.mmorpg.world.net.WorldStatePacket;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.HashMap;
import java.util.Map;

public class WebSocketBroadcaster implements Broadcaster {

  private final PlayerSessionRegistry sessionRegistry;
  private final GameState gameState;
  private final PacketCodec packetCodec;

  public WebSocketBroadcaster(
      PlayerSessionRegistry sessionRegistry,
      GameState gameState,
      PacketCodec packetCodec
  ) {
    this.sessionRegistry = sessionRegistry;
    this.gameState = gameState;
    this.packetCodec = packetCodec;
  }

  @Override
  public void sendPacket(String actorId, Packet packet) {
    sessionRegistry.sendPacket(actorId, packet);
  }

  @Override
  public void sendToMap(String mapId, Packet packet) {
    if (mapId == null || packet == null) {
      return;
    }
    String json = packetCodec.encode(packet).orElse(null);
    if (json == null) {
      return;
    }
    sessionRegistry.forEachOpenSession((playerId, session) ->
        gameState.findActor(playerId)
            .filter(actor -> actor.isOnMap(mapId))
            .ifPresent(actor -> sessionRegistry.sendRawJson(playerId, json))
    );
  }

  @Override
  public void sendToAll(Packet packet) {
    if (packet == null) {
      return;
    }
    String json = packetCodec.encode(packet).orElse(null);
    if (json == null) {
      return;
    }
    sessionRegistry.forEachOpenSession((playerId, session) ->
        sessionRegistry.sendRawJson(playerId, json)
    );
  }

  @Override
  public void broadcastByMap(Map<String, WorldStatePacket> stateByMap) {
    Map<String, String> encodedJsonByMap = new HashMap<>();

    sessionRegistry.forEachOpenSession((playerId, session) ->
        gameState.findActor(playerId).ifPresent(actor -> {
          WorldStatePacket state = stateByMap.get(actor.mapId);
          if (state == null) {
            return;
          }
          String json = encodedJsonByMap.computeIfAbsent(
              actor.mapId,
              ignored -> packetCodec.encode(state).orElse(null)
          );
          sessionRegistry.sendRawJson(playerId, json);
        })
    );
  }
}
