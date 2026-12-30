package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;
import com.github.srwaggon.mmorpg.item.ground.GroundItemPickupService;
import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.item.equipment.net.EquipItemInputPacket;
import com.github.srwaggon.mmorpg.item.equipment.net.UnequipItemInputPacket;
import com.github.srwaggon.mmorpg.item.net.DropItemInputPacket;
import com.github.srwaggon.mmorpg.item.net.PickupItemInputPacket;
import com.github.srwaggon.mmorpg.item.net.UseItemInputPacket;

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
