package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionService;

public class InteractionInputPacketHandler implements PacketHandler<Packet.InteractInputPacket> {
  private final PropInteractionService propInteractionService;

  public InteractionInputPacketHandler(
      PropInteractionService propInteractionService
  ) {
    this.propInteractionService = propInteractionService;
  }

  @Override
  public void handle(PacketInvocation<Packet.InteractInputPacket> invocation) {

    propInteractionService.tryInteract(
        invocation.gameState(),
        invocation.actor(),
        invocation.packet().targetPropId(),
        invocation.nowMs()
    );
  }
}
