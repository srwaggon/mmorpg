package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.prop.PropDefinitionEditorService;
import com.github.srwaggon.mmorpg.world.prop.net.SavePropDefinitionInputPacket;

public record SavePropDefinitionInputPacketHandler(
    MapEditorService mapEditorService,
    PropDefinitionEditorService propDefinitionEditorService
) implements PacketHandler<SavePropDefinitionInputPacket> {
  @Override
  public void handle(PacketInvocation<SavePropDefinitionInputPacket> invocation) {

    propDefinitionEditorService.saveDefinition(
        invocation.gameState(),
        invocation.packet().definition()
    );
  }
}
