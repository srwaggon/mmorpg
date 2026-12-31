package com.github.srwaggon.mmorpg.world.prop.container.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.prop.container.PropContainerService;

public class TransferContainerItemInputPacketHandler implements PacketHandler<TransferContainerItemInputPacket> {
  private final PropContainerService propContainerService;

  public TransferContainerItemInputPacketHandler(PropContainerService propContainerService) {
    this.propContainerService = propContainerService;
  }

  @Override
  public void handle(PacketInvocation<TransferContainerItemInputPacket> invocation) {
    propContainerService.transfer(invocation.gameState(), invocation.actor(), invocation.packet());
  }
}
