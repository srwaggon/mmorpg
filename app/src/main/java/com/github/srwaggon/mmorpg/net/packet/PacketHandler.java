package com.github.srwaggon.mmorpg.net.packet;

@FunctionalInterface
public interface PacketHandler<P extends Packet> {
  void handle(PacketInvocation<P> invocation);
}
