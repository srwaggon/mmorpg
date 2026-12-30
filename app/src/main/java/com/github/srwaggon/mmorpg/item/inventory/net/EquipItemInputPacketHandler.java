package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.item.equipment.net.EquipItemInputPacket;
import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class EquipItemInputPacketHandler implements PacketHandler<EquipItemInputPacket> {
  private final InventoryActionService inventoryActionService;

  public EquipItemInputPacketHandler(InventoryActionService inventoryActionService) {
    this.inventoryActionService = inventoryActionService;
  }

  @Override
  public void handle(PacketInvocation<EquipItemInputPacket> invocation) {
    inventoryActionService.equipFromSlot(invocation.actor(), invocation.packet().inventorySlotIndex());
  }
}
