package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.net.Packet;

@FunctionalInterface
public interface PacketHandler<P extends Packet> {
  void handle(PacketInvocation<P> invocation);
}
