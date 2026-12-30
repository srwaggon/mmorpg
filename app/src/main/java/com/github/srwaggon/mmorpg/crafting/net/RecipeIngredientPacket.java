package com.github.srwaggon.mmorpg.crafting.net;

public record RecipeIngredientPacket(
    String itemId,
    String displayName,
    String spriteId,
    int quantity
) {}
