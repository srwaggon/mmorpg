package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.RangedAttackResolver;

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
        .register(SelectTargetInputPacket.class, invocation -> {
          invocation.actor().targetActorId = invocation.packet().targetActorId();
        })
    ;
  }
}
