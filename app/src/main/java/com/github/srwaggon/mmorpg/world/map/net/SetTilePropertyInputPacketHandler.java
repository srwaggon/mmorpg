package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTilePropertyInputPacket;

public record SetTilePropertyInputPacketHandler(
    MapEditorService mapEditorService
) implements PacketHandler<SetTilePropertyInputPacket> {

  @Override
  public void handle(PacketInvocation<SetTilePropertyInputPacket> invocation) {
    mapEditorService.setTileProperties(
        invocation.gameState(),
        invocation.actor().mapId,
        invocation.packet().tileX(),
        invocation.packet().tileY(),
        invocation.packet().spriteId(),
        invocation.packet().foregroundSpriteId(),
        invocation.packet().blocksWalking(),
        invocation.packet().blocksFlying()
    );
  }
}
