package com.github.srwaggon.mmorpg.world.prop.interaction.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionService;

public class InteractionInputPacketHandler implements PacketHandler<InteractInputPacket> {
  private final PropInteractionService propInteractionService;

  public InteractionInputPacketHandler(
      PropInteractionService propInteractionService
  ) {
    this.propInteractionService = propInteractionService;
  }

  @Override
  public void handle(PacketInvocation<InteractInputPacket> invocation) {

    propInteractionService.tryInteract(
        invocation.gameState(),
        invocation.actor(),
        invocation.packet().targetPropId(),
        invocation.nowMs()
    );
  }
}
