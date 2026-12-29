package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.net.Packet.WorldStatePacket;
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
