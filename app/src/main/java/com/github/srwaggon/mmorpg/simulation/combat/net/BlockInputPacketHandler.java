package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class BlockInputPacketHandler implements PacketHandler<BlockInputPacket> {
  @Override
  public void handle(PacketInvocation<BlockInputPacket> invocation) {
    Actor actor = invocation.actor();
    boolean blocking = invocation.packet().isBlocking();
    long nowMs = invocation.nowMs();
    if (blocking) {
      actor.raiseShield(nowMs);
    } else {
      actor.lowerShield(nowMs, Actor.BLOCK_RECOVERY_MS);
    }
  }
}
