package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.equipment.net.UnequipItemInputPacket;
import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class UnequipItemInputPacketHandler implements PacketHandler<UnequipItemInputPacket> {
  private final InventoryActionService inventoryActionService;

  public UnequipItemInputPacketHandler(InventoryActionService inventoryActionService) {
    this.inventoryActionService = inventoryActionService;
  }

  @Override
  public void handle(PacketInvocation<UnequipItemInputPacket> invocation) {
    if (invocation.actor().equipment.equippedBlockProfile().isEmpty()) {
      invocation.actor().lowerShield(invocation.nowMs(), Actor.BLOCK_RECOVERY_MS);
    }
    inventoryActionService.unequipSlot(invocation.actor(), invocation.packet().slot());
  }
}
