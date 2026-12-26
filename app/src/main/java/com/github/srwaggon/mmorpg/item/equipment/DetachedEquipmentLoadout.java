package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class DetachedEquipmentLoadout implements EquipmentLoadout {

  private final EnumMap<EquipmentSlot, ItemStack> equippedBySlot = new EnumMap<>(EquipmentSlot.class);

  public Optional<ItemStack> itemInSlot(EquipmentSlot slot) {
    Objects.requireNonNull(slot, "slot must not be null");
    return Optional.ofNullable(equippedBySlot.get(slot));
  }

  public Optional<WeaponProfile> equippedWeapon() {
    return itemInSlot(EquipmentSlot.HAND_MAIN)
        .map(ItemStack::item)
        .map(ItemDefinition::getWeaponProfile);
  }

  public boolean equipFromInventory(Inventory inventory, int inventorySlotIndex) {
    Objects.requireNonNull(inventory, "inventory must not be null");
    Optional<ItemStack> candidateOptional = inventory.itemAt(inventorySlotIndex);
    if (candidateOptional.isEmpty()) {
      return false;
    }

    ItemStack candidateStack = candidateOptional.get();
    EquipmentSlot targetSlot = candidateStack.item().getEquipmentSlot();
    if (targetSlot == null) {
      return false;
    }

    ItemStack previouslyEquipped = equippedBySlot.get(targetSlot);
    inventory.setSlot(inventorySlotIndex, previouslyEquipped);
    equippedBySlot.put(targetSlot, candidateStack);
    return true;
  }

  public boolean unequipToInventory(EquipmentSlot slot, Inventory inventory) {
    Objects.requireNonNull(slot, "slot must not be null");
    Objects.requireNonNull(inventory, "inventory must not be null");

    ItemStack equippedStack = equippedBySlot.get(slot);
    if (equippedStack == null) {
      return false;
    }

    int overflow = inventory.addItem(equippedStack.item(), equippedStack.quantity());
    if (overflow > 0) {
      if (overflow < equippedStack.quantity()) {
        inventory.removeItem(equippedStack.item().getId(), equippedStack.quantity() - overflow);
      }
      return false;
    }

    equippedBySlot.remove(slot);
    return true;
  }

  public void setEquipped(EquipmentSlot slot, ItemStack stack) {
    Objects.requireNonNull(slot, "slot must not be null");
    if (stack == null) {
      equippedBySlot.remove(slot);
    } else {
      equippedBySlot.put(slot, stack);
    }
  }

  public Map<EquipmentSlot, ItemStack> snapshot() {
    return Collections.unmodifiableMap(new EnumMap<>(equippedBySlot));
  }
}
