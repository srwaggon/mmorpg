package com.github.srwaggon.mmorpg.net;

import java.util.Collection;
import java.util.Map;

public interface Broadcaster {
  void sendPacket(String actorId, Packet packet);

  default void sendToPlayers(Collection<String> actorIds, Packet packet) {
    if (actorIds != null && packet != null) {
      for (String actorId : actorIds) {
        sendPacket(actorId, packet);
      }
    }
  }

  void sendToMap(String mapId, Packet packet);

  void sendToAll(Packet packet);

  void broadcastByMap(Map<String, Packet.WorldStatePacket> worldStatesByMap);
}
