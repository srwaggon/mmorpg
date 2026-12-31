package com.github.srwaggon.mmorpg.world.prop.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.prop.PropDefinitionEditorService;

public class DeletePropDefinitionInputPacketHandler implements PacketHandler<DeletePropDefinitionInputPacket> {

  private final PropDefinitionEditorService propDefinitionEditorService;

  public DeletePropDefinitionInputPacketHandler(
      PropDefinitionEditorService propDefinitionEditorService
  ) {
    this.propDefinitionEditorService = propDefinitionEditorService;
  }

  @Override
  public void handle(PacketInvocation<DeletePropDefinitionInputPacket> invocation) {
    propDefinitionEditorService.deleteDefinition(
        invocation.gameState(),
        invocation.packet().definitionId()
    );
  }
}
