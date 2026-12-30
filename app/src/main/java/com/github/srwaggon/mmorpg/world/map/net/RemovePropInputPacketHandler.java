package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.prop.net.RemovePropInputPacket;

public record RemovePropInputPacketHandler(
    MapEditorService mapEditorService
) implements PacketHandler<RemovePropInputPacket> {
  @Override
  public void handle(PacketInvocation<RemovePropInputPacket> invocation) {

    invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
        mapEditorService.removeProp(
            tileMap,
            invocation.packet().propId()
        )
    );
  }
}
