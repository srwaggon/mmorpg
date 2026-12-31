package com.github.srwaggon.mmorpg.prop.interaction.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.prop.interaction.PropSessionService;

public class ClosePropSessionInputPacketHandler implements PacketHandler<ClosePropSessionInputPacket> {
  private final PropSessionService propSessionService;

  public ClosePropSessionInputPacketHandler(PropSessionService propSessionService) {
    this.propSessionService = propSessionService;
  }

  @Override
  public void handle(PacketInvocation<ClosePropSessionInputPacket> invocation) {
    propSessionService.closeAllSessions(invocation.actor());
  }
}
