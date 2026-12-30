package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.simulation.combat.MapSpawnsUpdatedEvent;

public class MapSpawnsUpdatedTranslator implements TypeHandler<MapSpawnsUpdatedEvent, GameEventPacket> {
  @Override
  public Class<MapSpawnsUpdatedEvent> handledType() {
    return MapSpawnsUpdatedEvent.class;
  }

  @Override
  public GameEventPacket handle(MapSpawnsUpdatedEvent event) {
    return new MapSpawnsUpdatedEventPacket(
        event.mapId(),
        event.spawns()
    );
  }
}
