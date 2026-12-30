package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class SelectTargetInputPacketHandler implements PacketHandler<SelectTargetInputPacket> {
  @Override
  public void handle(PacketInvocation<SelectTargetInputPacket> invocation) {
    invocation.actor().targetActorId = invocation.packet().targetActorId();
  }
}
