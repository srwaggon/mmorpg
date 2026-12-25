package com.github.srwaggon.mmorpg.simulation;

import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.social.ChatDeliveredEvent;
import com.github.srwaggon.mmorpg.world.map.tile.TileMap;

import java.util.List;
import java.util.Map;

public interface Broadcaster {
  void sendMapData(String actorId, TileMap tileMap);

  void broadcastByMap(Map<String, Packet.WorldStatePacket> worldStatesByMap);

  void deliverChat(List<ChatDeliveredEvent> chatEvents);
}
