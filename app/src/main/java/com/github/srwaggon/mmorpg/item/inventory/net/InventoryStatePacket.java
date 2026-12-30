package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.net.packet.Packet;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record InventoryStatePacket(
    int capacity,
    List<InventorySlotStatePacket> slots,
    Map<EquipmentSlot, InventorySlotStatePacket> equipped
) implements Packet {
  public static InventoryStatePacket from(Actor actor) {
    List<InventorySlotStatePacket> slotPackets = new ArrayList<>();
    List<ItemStack> rawSlots = actor.inventory.slotsSnapshot();
    for (int index = 0; index < rawSlots.size(); index++) {
      ItemStack stack = rawSlots.get(index);
      if (stack != null) {
        boolean isEquipped = actor.equipment.isInventorySlotEquipped(index);
        slotPackets.add(InventorySlotStatePacket.from(index, stack, isEquipped));
      }
    }

    Map<EquipmentSlot, InventorySlotStatePacket> equippedPackets = new EnumMap<>(EquipmentSlot.class);
    actor.equipment.snapshot().forEach((slot, stack) ->
        equippedPackets.put(slot, InventorySlotStatePacket.from(-1, stack, true))
    );

    return new InventoryStatePacket(actor.inventory.capacity(), slotPackets, equippedPackets);
  }
}
