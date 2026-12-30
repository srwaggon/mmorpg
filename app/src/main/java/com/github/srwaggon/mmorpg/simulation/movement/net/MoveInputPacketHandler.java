package com.github.srwaggon.mmorpg.simulation.movement.net;

import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class MoveInputPacketHandler implements PacketHandler<MoveInputPacket> {
  @Override
  public void handle(PacketInvocation<MoveInputPacket> invocation) {
    if (invocation.actor().isAlive()) {
      invocation.actor().velocityX = Math.clamp(invocation.packet().dx(), -1f, 1f);
      invocation.actor().velocityY = Math.clamp(invocation.packet().dy(), -1f, 1f);
    }
  }
}
