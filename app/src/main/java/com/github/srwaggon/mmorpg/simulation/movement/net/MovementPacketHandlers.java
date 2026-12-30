package com.github.srwaggon.mmorpg.simulation.movement.net;

import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;

public final class MovementPacketHandlers {

  private MovementPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder
  ) {
    builder.register(MoveInputPacket.class, new MoveInputPacketHandler());
  }
}
