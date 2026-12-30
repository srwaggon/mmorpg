package com.github.srwaggon.mmorpg.crafting.net;

import com.github.srwaggon.mmorpg.crafting.CraftingService;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class CraftItemInputPacketHandler implements PacketHandler<CraftItemInputPacket> {
  private final CraftingService craftingService;

  public CraftItemInputPacketHandler(CraftingService craftingService) {
    this.craftingService = craftingService;
  }

  @Override
  public void handle(PacketInvocation<CraftItemInputPacket> invocation) {
    craftingService.craft(
        invocation.gameState(),
        invocation.actor(),
        invocation.packet().recipeId(),
        invocation.packet().stationPropId()
    );
  }
}
