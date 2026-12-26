package com.github.srwaggon.mmorpg.item.inventory;

import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Inventory {

  private List<ItemStack> slots;

  public Inventory(int capacity) {
    if (capacity <= 0) {
      throw new IllegalArgumentException("Capacity must be at least 1");
    }
    this.slots = new ArrayList<>(Collections.nCopies(capacity, null));
  }

  public int capacity() {
    return slots.size();
  }

  public int addItem(
      ItemDefinition item,
      int quantity
  ) {
    Objects.requireNonNull(item, "item must not be null");
    if (quantity <= 0) {
      throw new IllegalArgumentException("quantity must be at least 1");
    }

    int remainingQuantity = fillExistingStacks(item, quantity);
    return fillEmptySlots(item, remainingQuantity);
  }

  public boolean removeItem(String itemId, int quantity) {
    Objects.requireNonNull(itemId, "itemId must not be null");
    if (quantity < 1) {
      throw new IllegalArgumentException("quantity must be at lesat 1");
    }
    if (countOf(itemId) < quantity) {
      return false;
    }

    int remainingToRemove = quantity;
    for (int slotIndex = slots.size() - 1; slotIndex >= 0 && remainingToRemove > 0; slotIndex--) {
      ItemStack existingStack = slots.get(slotIndex);
      if (existingStack == null || !existingStack.item().itemId().equals(itemId)) {
        continue;
      }

      if (existingStack.quantity() <= remainingToRemove) {
        remainingToRemove -= existingStack.quantity();
        slots.set(slotIndex, null);
      } else {
        slots.set(slotIndex, existingStack.withQuantity(existingStack.quantity() - remainingToRemove));
        remainingToRemove = 0;
      }
    }
    return true;
  }

  public Optional<ItemStack> removeSlot(int slotIndex) {
    validateSlotIndex(slotIndex);
    ItemStack existing = slots.get(slotIndex);
    slots.set(slotIndex, null);
    return Optional.ofNullable(existing);
  }

  public void setSlot(int slotIndex, ItemStack stack) {
    validateSlotIndex(slotIndex);
    slots.set(slotIndex, stack);
  }

  public int countOf(String itemId) {
    Objects.requireNonNull(itemId, "itemId must not be null");
    int totalCount = 0;
    for (ItemStack stack : slots) {
      if (stack != null && stack.item().itemId().equals(itemId)) {
        totalCount += stack.quantity();
      }
    }
    return totalCount;
  }

  public Optional<ItemStack> itemAt(int slotIndex) {
    validateSlotIndex(slotIndex);
    return Optional.ofNullable(slots.get(slotIndex));
  }

  public List<ItemStack> slotsSnapshot() {
    return Collections.unmodifiableList(new ArrayList<>(slots));
  }

  private int fillExistingStacks(ItemDefinition item, int quantity) {
    if (!item.isStackable()) {
      return quantity;
    }

    int remaining = quantity;
    for (int slotIndex = 0; slotIndex < slots.size() && remaining > 0; slotIndex++) {
      ItemStack existing = slots.get(slotIndex);
      if (existing == null || !existing.item().itemId().equals(item.itemId())) {
        continue;
      }

      int availableSpace = item.maximumStackSize() - existing.quantity();
      if (availableSpace > 0) {
        int transferAmount = Math.min(availableSpace, remaining);
        slots.set(slotIndex, existing.withQuantity(existing.quantity() + transferAmount));
        remaining -= transferAmount;
      }
    }
    return remaining;
  }

  private int fillEmptySlots(ItemDefinition item, int quantity) {
    int remaining = quantity;
    for (int slotIndex = 0; slotIndex < slots.size() && remaining > 0; slotIndex++) {
      if (slots.get(slotIndex) != null) {
        continue;
      }
      int stackAmount = Math.min(item.maximumStackSize(), remaining);
      slots.set(slotIndex, new ItemStack(item, stackAmount));
      remaining -= stackAmount;
    }
    return remaining;
  }

  private void validateSlotIndex(int slotIndex) {
    if (slotIndex < 0 || slotIndex >= slots.size()) {
      throw new IndexOutOfBoundsException("slotIndex out of bounds: " + slotIndex);
    }
  }

  public boolean moveOrMergeSlot(int fromIndex, int toIndex) {
    return moveOrMergeSlot(fromIndex, toIndex, null);
  }

  public boolean moveOrMergeSlot(int fromIndex, int toIndex, Integer requestedQuantity) {
    if (fromIndex < 0 || fromIndex >= slots.size()
        || toIndex < 0 || toIndex >= slots.size()
        || fromIndex == toIndex) {
      return false;
    }

    ItemStack sourceStack = slots.get(fromIndex);
    if (sourceStack == null) {
      return false;
    }

    int moveQuantity = requestedQuantity == null
        ? sourceStack.quantity()
        : Math.clamp(requestedQuantity, 1, sourceStack.quantity());
    boolean isPartialMove = moveQuantity < sourceStack.quantity();

    ItemStack destinationStack = slots.get(toIndex);
    if (destinationStack == null) {
      slots.set(toIndex, sourceStack.withQuantity(moveQuantity));
      slots.set(fromIndex, isPartialMove
          ? sourceStack.withQuantity(sourceStack.quantity() - moveQuantity)
          : null);
      return true;
    }

    ItemDefinition sourceItem = sourceStack.item();
    if (sourceItem.isStackable()
        && sourceItem.getId().equals(destinationStack.item().getId())
        && destinationStack.quantity() < sourceItem.getMaximumStackSize()) {
      int availableSpace = sourceItem.getMaximumStackSize() - destinationStack.quantity();
      int transferAmount = Math.min(availableSpace, moveQuantity);
      slots.set(toIndex, destinationStack.withQuantity(destinationStack.quantity() + transferAmount));

      int remainingSource = sourceStack.quantity() - transferAmount;
      slots.set(fromIndex, remainingSource > 0 ? sourceStack.withQuantity(remainingSource) : null);
      return true;
    }

    if (isPartialMove) {
      return false;
    }

    slots.set(toIndex, sourceStack);
    slots.set(fromIndex, destinationStack);
    return true;
  }


}
