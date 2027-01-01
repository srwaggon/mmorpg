package com.github.srwaggon.mmorpg.ability.net;

import com.github.srwaggon.mmorpg.ability.AbilityCastService;
import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;

public final class AbilityPacketHandlers {
  private AbilityPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      AbilityCastService abilityCastService
  ) {
    builder.register(CastAbilityInputPacket.class, new CastAbilityInputPacketHandler(abilityCastService));
  }
}
