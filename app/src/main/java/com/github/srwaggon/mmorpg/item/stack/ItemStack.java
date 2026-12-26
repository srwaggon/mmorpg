package com.github.srwaggon.mmorpg.item.stack;

import com.github.srwaggon.mmorpg.item.ItemDefinition;

import java.util.Objects;

public record ItemStack(
    ItemDefinition item,
    int quantity
) {
  public ItemStack {
    Objects.requireNonNull(item, "item must not be null");
    if (quantity < 1) {
      throw new IllegalArgumentException("quantity must be at least 1");
    }
    if (quantity > item.maximumStackSize()) {
      throw new IllegalArgumentException("quantity exceeds maximumStackSize");
    }
  }

  public ItemStack withQuantity(int updatedQuantity) {
    return new ItemStack(item, updatedQuantity);
  }
}
