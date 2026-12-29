package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.net.OutboundMessage;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.map.PlayerMapChangedEvent;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.util.List;

public record PlayerMapChangedTranslator() implements TypeHandler<PlayerMapChangedEvent, List<OutboundMessage>> {

  @Override
  public Class<PlayerMapChangedEvent> handledType() {
    return PlayerMapChangedEvent.class;
  }

  @Override
  public List<OutboundMessage> handle(PlayerMapChangedEvent event) {
    TileMap destination = event.destinationMap();
    return List.of(OutboundMessage.beforeSnapshotToPlayer(
        event.playerId(),
        new Packet.MapDataPacket(
            destination.id,
            TileMap.TILE_SIZE,
            destination.getWorldCoordinate().orElse(null),
            destination.tiles(),
            destination.spawns()
        )
    ));
  }
}
