package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.WorldEvent.MapSpawnsUpdated;

public class MapSpawnsUpdatedPacketMapper implements TypeHandler<MapSpawnsUpdated, GameEvent> {
  @Override
  public Class<MapSpawnsUpdated> handledType() {
    return MapSpawnsUpdated.class;
  }

  @Override
  public GameEvent handle(MapSpawnsUpdated event) {
    return new Packet.MapSpawnsUpdatedEvent(
        event.mapId(),
        event.spawns()
    );
  }
}
