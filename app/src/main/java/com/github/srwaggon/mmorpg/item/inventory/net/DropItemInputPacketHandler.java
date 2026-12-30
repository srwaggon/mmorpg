package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.item.net.DropItemInputPacket;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class DropItemInputPacketHandler implements PacketHandler<DropItemInputPacket> {
  private final InventoryActionService inventoryActionService;

  public DropItemInputPacketHandler(InventoryActionService inventoryActionService) {
    this.inventoryActionService = inventoryActionService;
  }

  @Override
  public void handle(PacketInvocation<DropItemInputPacket> invocation) {
    if (invocation.actor().equipment.equippedBlockProfile().isEmpty()) {
      invocation.actor().lowerShield(invocation.nowMs(), Actor.BLOCK_RECOVERY_MS);
    }
    inventoryActionService.dropFromSlot(
        invocation.gameState(),
        invocation.actor(),
        invocation.packet().inventorySlotIndex(),
        invocation.packet().quantity(),
        invocation.nowMs()
    );
  }
}
