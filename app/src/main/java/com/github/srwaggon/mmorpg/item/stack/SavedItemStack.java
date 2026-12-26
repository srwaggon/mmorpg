package com.github.srwaggon.mmorpg.item.stack;

public record SavedItemStack(
    int slotIndex,
    String itemId,
    int quantity
) {}
