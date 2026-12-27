package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface EquipmentLoadout {

  Optional<ItemStack> itemInSlot(EquipmentSlot slot);

  default Optional<WeaponProfile> equippedWeapon() {
    return itemInSlot(EquipmentSlot.HAND_MAIN)
        .map(ItemStack::item)
        .map(ItemDefinition::weaponProfile);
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

  default void onInventorySlotsSwapped(int firstSlotIndex, int secondSlotIndex) {}

  default int totalDeflection(DamageType damageType) {
    int total = 0;
    for (EquipmentSlot slot : EquipmentSlot.values()) {
      total += itemInSlot(slot)
          .map(ItemStack::item)
          .map(ItemDefinition::armorProfile)
          .map(profile -> profile.deflectionFor(damageType))
          .orElse(0);
    }
    return total;
  }

  default int totalResistance(DamageType damageType) {
    int total = 0;
    for (EquipmentSlot slot : EquipmentSlot.values()) {
      total += itemInSlot(slot)
          .map(ItemStack::item)
          .map(ItemDefinition::armorProfile)
          .map(profile -> profile.resistanceFor(damageType))
          .orElse(0);
    }
    return total;
  }

  default int totalReduction(DamageType damageType) {
    int total = 0;
    for (EquipmentSlot slot : EquipmentSlot.values()) {
      total += itemInSlot(slot)
          .map(ItemStack::item)
          .map(ItemDefinition::armorProfile)
          .map(profile -> profile.reductionFor(damageType))
          .orElse(0);
    }
    return total;
  }

  default Optional<BlockProfile> equippedBlockProfile() {
    return itemInSlot(EquipmentSlot.HAND_OFF)
        .map(ItemStack::item)
        .map(ItemDefinition::blockProfile)
        .or(() -> itemInSlot(EquipmentSlot.HAND_MAIN)
            .map(ItemStack::item)
            .map(ItemDefinition::blockProfile));
  }

  default boolean consumeEquipped(EquipmentSlot slot, Inventory inventory, int quantity) {
    return false;
  }

  default boolean equipMatchingAmmunition(AmmunitionType requiredType) {
    return false;
  }
}
