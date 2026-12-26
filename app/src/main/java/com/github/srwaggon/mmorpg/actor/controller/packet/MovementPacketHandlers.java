package com.github.srwaggon.mmorpg.actor.controller.packet;

import static com.github.srwaggon.mmorpg.net.Packet.MoveInputPacket;

public final class MovementPacketHandlers {

  private MovementPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder
  ) {
    builder.register(MoveInputPacket.class, new MoveInputPacketHandler());
  }
}
