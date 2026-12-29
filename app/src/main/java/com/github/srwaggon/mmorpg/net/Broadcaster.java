package com.github.srwaggon.mmorpg.net;

import java.util.Map;

public interface Broadcaster {
  void sendPacket(String actorId, Packet packet);

  void broadcastByMap(Map<String, Packet.WorldStatePacket> worldStatesByMap);
}
