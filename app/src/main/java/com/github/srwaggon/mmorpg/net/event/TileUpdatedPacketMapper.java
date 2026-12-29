package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.WorldEvent.TileUpdated;

public class TileUpdatedPacketMapper implements TypeHandler<TileUpdated, GameEvent> {
  @Override
  public Class<TileUpdated> handledType() {
    return TileUpdated.class;
  }

  @Override
  public GameEvent handle(TileUpdated event) {
    return new Packet.TileUpdatedEvent(
        event.mapId(),
        event.tileX(),
        event.tileY(),
        event.tile()
    );
  }
}
