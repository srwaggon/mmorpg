package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface EquipmentLoadout {

  Optional<ItemStack> itemInSlot(EquipmentSlot slot);

  default Optional<WeaponProfile> equippedWeapon() {
    return itemInSlot(EquipmentSlot.HAND_MAIN)
        .map(ItemStack::item)
        .map(item -> item.weaponProfile());
  }

  boolean equipFromInventory(Inventory inventory, int inventorySlotIndex);

  boolean unequipToInventory(EquipmentSlot slot, Inventory inventory);

  default void onInventorySlotCleared(int inventorySlotIndex) {}

  default boolean isInventorySlotEquipped(int inventorySlotIndex) {
    return equippedBagSlotIndices().contains(inventorySlotIndex);
  }

  default Set<Integer> equippedBagSlotIndices() {
    return Set.of();
  }

  Map<EquipmentSlot, ItemStack> snapshot();
}
