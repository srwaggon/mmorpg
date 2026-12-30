package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTileWarpInputPacket;

public record SetTileWarpInputPacketHandler(
    MapEditorService mapEditorService
) implements PacketHandler<SetTileWarpInputPacket> {
  @Override
  public void handle(PacketInvocation<SetTileWarpInputPacket> invocation) {
    invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
        mapEditorService.setTileWarp(
            invocation.gameState(),
            tileMap,
            invocation.packet().tileX(),
            invocation.packet().tileY(),
            invocation.packet().targetMapId(),
            invocation.packet().worldCoordinate(),
            invocation.packet().targetTileX(),
            invocation.packet().targetTileY()
        )
    );
  }
}
