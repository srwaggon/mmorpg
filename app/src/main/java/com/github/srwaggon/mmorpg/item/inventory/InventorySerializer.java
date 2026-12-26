package com.github.srwaggon.mmorpg.item.inventory;

import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.item.stack.SavedItemStack;

import java.util.ArrayList;
import java.util.List;

public class InventorySerializer {

  private final ItemRegistry itemRegistry;

  public InventorySerializer(
      ItemRegistry itemRegistry
  ) {
    this.itemRegistry = itemRegistry;
  }

  public List<SavedItemStack> serialize(Inventory inventory) {
    List<SavedItemStack> savedSlots = new ArrayList<>();
    if (inventory == null) {
      return savedSlots;
    }

    List<ItemStack> slots = inventory.slotsSnapshot();
    for (int slotIndex = 0; slotIndex < slots.size(); slotIndex++) {
      ItemStack stack = slots.get(slotIndex);
      if (stack != null) {
        savedSlots.add(new SavedItemStack(slotIndex, stack.item().getId(), stack.quantity()));
      }
    }
    return savedSlots;
  }

  public Inventory hydrate(List<SavedItemStack> inventorySlots, int capacity) {
    Inventory inventory = new Inventory(capacity);
    if (inventorySlots != null) {
      for (SavedItemStack savedStack : inventorySlots) {
        if (savedStack.slotIndex() >= 0 && savedStack.slotIndex() < inventory.capacity()) {
          itemRegistry.findById(savedStack.itemId()).ifPresent(definition -> {
            int clampedQuantity = Math.min(savedStack.quantity(), definition.getMaximumStackSize());
            if (clampedQuantity >= 1) {
              inventory.setSlot(savedStack.slotIndex(), new ItemStack(definition, clampedQuantity));
            }
          });
        }
      }
    }
    return inventory;
  }
}
