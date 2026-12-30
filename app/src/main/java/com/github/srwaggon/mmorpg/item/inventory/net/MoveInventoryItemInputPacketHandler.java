package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class MoveInventoryItemInputPacketHandler implements PacketHandler<MoveInventoryItemInputPacket> {
  private final InventoryActionService inventoryActionService;

  public MoveInventoryItemInputPacketHandler(InventoryActionService inventoryActionService) {
    this.inventoryActionService = inventoryActionService;
  }

  @Override
  public void handle(PacketInvocation<MoveInventoryItemInputPacket> invocation) {
    inventoryActionService.moveSlot(
        invocation.actor(),
        invocation.packet().fromSlotIndex(),
        invocation.packet().toSlotIndex(),
        invocation.packet().quantity()
    );
  }
}
