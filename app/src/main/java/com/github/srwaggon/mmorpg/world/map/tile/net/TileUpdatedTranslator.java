package com.github.srwaggon.mmorpg.world.map.tile.net;

import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.map.tile.TileUpdatedEvent;

public class TileUpdatedTranslator implements TypeHandler<TileUpdatedEvent, GameEventPacket> {
  @Override
  public Class<TileUpdatedEvent> handledType() {
    return TileUpdatedEvent.class;
  }

  @Override
  public GameEventPacket handle(TileUpdatedEvent event) {
    return new TileUpdatedEventPacket(
        event.mapId(),
        event.tileX(),
        event.tileY(),
        event.tile()
    );
  }
}
