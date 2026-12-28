package com.github.srwaggon.mmorpg.simulation.time;

import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.chat.ChatDeliveredEvent;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.util.List;
import java.util.Map;

public interface Broadcaster {
  void sendMapData(String actorId, TileMap tileMap);

  void sendInventoryState(String actorId, Packet.InventoryStatePacket inventoryState);

  void broadcastByMap(Map<String, Packet.WorldStatePacket> worldStatesByMap);

  void deliverChat(List<ChatDeliveredEvent> chatEvents);

  void sendPacket(String actorId, Packet packet);

}
