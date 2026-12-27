package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ground.GroundItemPickupService;
import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.net.Packet.DropItemInputPacket;
import com.github.srwaggon.mmorpg.net.Packet.EquipItemInputPacket;
import com.github.srwaggon.mmorpg.net.Packet.MoveInventoryItemInputPacket;
import com.github.srwaggon.mmorpg.net.Packet.PickupItemInputPacket;
import com.github.srwaggon.mmorpg.net.Packet.UnequipItemInputPacket;
import com.github.srwaggon.mmorpg.net.Packet.UseItemInputPacket;

public final class InventoryPacketHandlers {

  private InventoryPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      GroundItemPickupService pickupService,
      InventoryActionService inventoryActionService
  ) {
    builder
        .register(PickupItemInputPacket.class, invocation ->
            pickupService.tryPickup(invocation.gameState(), invocation.actor(), invocation.packet().groundItemId()))
        .register(EquipItemInputPacket.class, invocation ->
            inventoryActionService.equipFromSlot(invocation.actor(), invocation.packet().inventorySlotIndex()))
        .register(UnequipItemInputPacket.class, invocation -> {
          if (invocation.actor().equipment.equippedBlockProfile().isEmpty()) {
            invocation.actor().lowerShield(invocation.nowMs(), Actor.BLOCK_RECOVERY_MS);
          }
          inventoryActionService.unequipSlot(invocation.actor(), invocation.packet().slot());
        })
        .register(UseItemInputPacket.class, invocation ->
            inventoryActionService.useSlot(invocation.actor(), invocation.packet().inventorySlotIndex()))
        .register(DropItemInputPacket.class, invocation -> {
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
        })
        .register(MoveInventoryItemInputPacket.class, invocation ->
            inventoryActionService.moveSlot(
                invocation.actor(),
                invocation.packet().fromSlotIndex(),
                invocation.packet().toSlotIndex(),
                invocation.packet().quantity()
            ));
  }

}
