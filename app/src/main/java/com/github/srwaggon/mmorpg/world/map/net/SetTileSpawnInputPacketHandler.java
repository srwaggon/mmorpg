package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTileSpawnInputPacket;

public record SetTileSpawnInputPacketHandler(
    MapEditorService mapEditorService
) implements PacketHandler<SetTileSpawnInputPacket> {
  @Override
  public void handle(PacketInvocation<SetTileSpawnInputPacket> invocation) {
    invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
        mapEditorService.setTileSpawn(
            invocation.gameState(),
            tileMap,
            invocation.packet().tileX(),
            invocation.packet().tileY(),
            invocation.packet().templateId(),
            invocation.packet().nameOverride()
        )
    );
  }
}
