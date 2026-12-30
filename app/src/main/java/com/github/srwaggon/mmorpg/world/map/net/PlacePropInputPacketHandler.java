package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.prop.net.PlacePropInputPacket;

public record PlacePropInputPacketHandler(
    MapEditorService mapEditorService
) implements PacketHandler<PlacePropInputPacket> {
  @Override
  public void handle(PacketInvocation<PlacePropInputPacket> invocation) {

    invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
        mapEditorService.placeProp(
            tileMap,
            invocation.packet().definitionId(),
            invocation.packet().x(),
            invocation.packet().y(),
            invocation.packet().customText()
        )
    );
  }
}
