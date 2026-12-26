package com.github.srwaggon.mmorpg.actor.controller.packet;

import static com.github.srwaggon.mmorpg.net.Packet.MoveInputPacket;

public class MoveInputPacketHandler implements PacketHandler<MoveInputPacket> {
  @Override
  public void handle(PacketInvocation<MoveInputPacket> invocation) {
    if (invocation.actor().isAlive()) {
      invocation.actor().velocityX = Math.clamp(invocation.packet().dx(), -1f, 1f);
      invocation.actor().velocityY = Math.clamp(invocation.packet().dy(), -1f, 1f);
    }
  }
}
