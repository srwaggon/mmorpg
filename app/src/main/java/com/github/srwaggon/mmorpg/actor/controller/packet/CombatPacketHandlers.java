package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.net.Packet.BlockInputPacket;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.RangedAttackResolver;

import static com.github.srwaggon.mmorpg.net.Packet.AttackInputPacket;

public class CombatPacketHandlers {

  private CombatPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      MeleeResolver meleeResolver,
      RangedAttackResolver rangedAttackResolver
  ) {
    builder
        .register(AttackInputPacket.class, new AttackInputPacketHandler(meleeResolver, rangedAttackResolver))
        .register(BlockInputPacket.class, new BlockInputPacketHandler())
        .register(Packet.SelectTargetInputPacket.class, invocation -> {
          invocation.actor().targetActorId = invocation.packet().targetActorId();
        })
    ;
  }
}
