package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class InPlaceEquipmentLoadout implements EquipmentLoadout {

  private final Inventory inventory;
  private final EnumMap<EquipmentSlot, Integer> bagSlotByEquipmentSlot = new EnumMap<>(EquipmentSlot.class);

  public InPlaceEquipmentLoadout(Inventory inventory) {
    this.inventory = Objects.requireNonNull(inventory, "inventory must not be null");
  }

  @Override
  public Optional<ItemStack> itemInSlot(EquipmentSlot slot) {
    Objects.requireNonNull(slot, "slot must not be null");
    Integer bagSlotIndex = bagSlotByEquipmentSlot.get(slot);
    if (bagSlotIndex == null) {
      return Optional.empty();
    }
    return inventory.itemAt(bagSlotIndex);
  }

  @Override
  public boolean equipFromInventory(Inventory targetInventory, int inventorySlotIndex) {
    Optional<ItemStack> candidateOptional = inventory.itemAt(inventorySlotIndex);
    if (candidateOptional.isEmpty()) {
      return false;
    }

    ItemStack candidateStack = candidateOptional.get();
    EquipmentSlot targetSlot = candidateStack.item().equipmentSlot();
    if (targetSlot == null) {
      return false;
    }

    Integer currentBagSlot = bagSlotByEquipmentSlot.get(targetSlot);
    if (currentBagSlot != null && currentBagSlot == inventorySlotIndex) {
      bagSlotByEquipmentSlot.remove(targetSlot);
      return true;
    }

    bagSlotByEquipmentSlot.put(targetSlot, inventorySlotIndex);
    return true;
  }

  @Override
  public boolean unequipToInventory(EquipmentSlot slot, Inventory targetInventory) {
    Objects.requireNonNull(slot, "slot must not be null");
    return bagSlotByEquipmentSlot.remove(slot) != null;
  }

  @Override
  public void onInventorySlotCleared(int inventorySlotIndex) {
    bagSlotByEquipmentSlot.values().removeIf(slotIndex -> slotIndex == inventorySlotIndex);
  }

  @Override
  public Set<Integer> equippedBagSlotIndices() {
    return Set.copyOf(bagSlotByEquipmentSlot.values());
  }

  public Map<EquipmentSlot, Integer> bagSlotSnapshot() {
    return Collections.unmodifiableMap(new EnumMap<>(bagSlotByEquipmentSlot));
  }

  public void setEquippedBagSlot(EquipmentSlot slot, int bagSlotIndex) {
    Objects.requireNonNull(slot, "slot must not be null");
    if (inventory.itemAt(bagSlotIndex).isPresent()) {
      bagSlotByEquipmentSlot.put(slot, bagSlotIndex);
    }
  }

  @Override
  public Map<EquipmentSlot, ItemStack> snapshot() {
    EnumMap<EquipmentSlot, ItemStack> result = new EnumMap<>(EquipmentSlot.class);
    bagSlotByEquipmentSlot.forEach((slot, bagIndex) ->
        inventory.itemAt(bagIndex).ifPresent(stack -> result.put(slot, stack))
    );
    return Collections.unmodifiableMap(result);
  }

  @Override
  public void onInventorySlotsSwapped(int firstSlotIndex, int secondSlotIndex) {
    bagSlotByEquipmentSlot.replaceAll((slot, currentIndex) -> {
      if (currentIndex == firstSlotIndex) {
        return secondSlotIndex;
      }
      if (currentIndex == secondSlotIndex) {
        return firstSlotIndex;
      }
      return currentIndex;
    });
  }

  @Override
  public boolean consumeEquipped(EquipmentSlot slot, Inventory targetInventory, int quantity) {
    Objects.requireNonNull(slot, "slot must not be null");
    if (quantity <= 0) {
      throw new IllegalArgumentException("quantity must be at least 1");
    }
    Integer bagSlotIndex = bagSlotByEquipmentSlot.get(slot);
    if (bagSlotIndex == null) {
      return false;
    }
    Optional<ItemStack> stackOptional = inventory.itemAt(bagSlotIndex);
    if (stackOptional.isEmpty() || stackOptional.get().quantity() < quantity) {
      return false;
    }
    ItemStack stack = stackOptional.get();
    if (stack.quantity() == quantity) {
      inventory.removeSlot(bagSlotIndex);
      onInventorySlotCleared(bagSlotIndex);
    } else {
      inventory.setSlot(bagSlotIndex, stack.withQuantity(stack.quantity() - quantity));
    }
    return true;
  }

  @Override
  public boolean equipMatchingAmmunition(AmmunitionType requiredType) {
    if (requiredType == null) {
      return false;
    }
    for (int slotIndex = 0; slotIndex < inventory.capacity(); slotIndex++) {
      Optional<ItemStack> candidateOptional = inventory.itemAt(slotIndex);
      if (candidateOptional.isEmpty()) {
        continue;
      }
      ItemStack candidate = candidateOptional.get();
      if (candidate.item().equipmentSlot() != EquipmentSlot.AMMUNITION) {
        continue;
      }
      AmmunitionProfile profile = candidate.item().ammunitionProfile();
      if (profile != null && profile.ammunitionType() == requiredType) {
        bagSlotByEquipmentSlot.put(EquipmentSlot.AMMUNITION, slotIndex);
        return true;
      }
    }
    return false;
  }

}
