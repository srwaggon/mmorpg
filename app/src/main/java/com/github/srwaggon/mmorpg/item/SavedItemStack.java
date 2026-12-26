package com.github.srwaggon.mmorpg.item;

public record SavedItemStack(
    int slotIndex,
    String itemId,
    int quantity
) {}
