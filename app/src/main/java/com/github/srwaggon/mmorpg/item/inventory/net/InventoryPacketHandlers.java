package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.item.equipment.net.EquipItemInputPacket;
import com.github.srwaggon.mmorpg.item.equipment.net.UnequipItemInputPacket;
import com.github.srwaggon.mmorpg.item.ground.GroundItemPickupService;
import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.item.net.DropItemInputPacket;
import com.github.srwaggon.mmorpg.item.net.PickupItemInputPacket;
import com.github.srwaggon.mmorpg.item.net.UseItemInputPacket;
import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;

public final class InventoryPacketHandlers {

  private InventoryPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      GroundItemPickupService pickupService,
      InventoryActionService inventoryActionService
  ) {
    builder
        .register(PickupItemInputPacket.class, new PickupItemInputPacketHandler(pickupService))
        .register(EquipItemInputPacket.class, new EquipItemInputPacketHandler(inventoryActionService))
        .register(UnequipItemInputPacket.class, new UnequipItemInputPacketHandler(inventoryActionService))
        .register(UseItemInputPacket.class, new UseItemInputPacketHandler(inventoryActionService))
        .register(DropItemInputPacket.class, new DropItemInputPacketHandler(inventoryActionService))
        .register(MoveInventoryItemInputPacket.class, new MoveInventoryItemInputPacketHandler(inventoryActionService));
  }

}
