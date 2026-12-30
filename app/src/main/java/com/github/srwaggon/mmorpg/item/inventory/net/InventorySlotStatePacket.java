package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;

import jakarta.annotation.Nullable;

public record InventorySlotStatePacket(
    int slotIndex,
    String itemId,
    String displayName,
    String type,
    String spriteId,
    int quantity,
    @Nullable EquipmentSlot equipmentSlot,
    @Nullable WeaponProfile weaponProfile,
    boolean equipped
) {
  public static InventorySlotStatePacket from(
      int slotIndex,
      ItemStack stack,
      boolean equipped
  ) {
    ItemDefinition item = stack.item();
    return new InventorySlotStatePacket(
        slotIndex,
        item.id(),
        item.displayName(),
        item.type().name(),
        item.spriteId(),
        stack.quantity(),
        item.equipmentSlot(),
        item.weaponProfile(),
        equipped
    );
  }
}
