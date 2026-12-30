package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.item.net.UseItemInputPacket;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class UseItemInputPacketHandler implements PacketHandler<UseItemInputPacket> {
  private final InventoryActionService inventoryActionService;

  public UseItemInputPacketHandler(InventoryActionService inventoryActionService) {
    this.inventoryActionService = inventoryActionService;
  }

  @Override
  public void handle(PacketInvocation<UseItemInputPacket> invocation) {
    inventoryActionService.useSlot(invocation.gameState(), invocation.actor(), invocation.packet().inventorySlotIndex(), invocation.nowMs());
  }
}
