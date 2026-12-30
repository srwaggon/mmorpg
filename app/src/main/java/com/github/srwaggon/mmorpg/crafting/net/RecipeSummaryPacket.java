package com.github.srwaggon.mmorpg.crafting.net;

import com.github.srwaggon.mmorpg.crafting.RecipeDefinition;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;

import java.util.List;

import jakarta.annotation.Nullable;

public record RecipeSummaryPacket(
    String id,
    String displayName,
    @Nullable String requiredStationType,
    int requiredStationTier,
    List<RecipeIngredientPacket> ingredients,
    String outputItemId,
    String outputDisplayName,
    String outputSpriteId,
    int outputQuantity
) {
  public static RecipeSummaryPacket from(RecipeDefinition recipe, ItemRegistry itemRegistry) {
    List<RecipeIngredientPacket> ingredientPackets = recipe.ingredients().stream()
        .map(ing -> {
          ItemDefinition def = itemRegistry.findById(ing.itemId()).orElse(null);
          return new RecipeIngredientPacket(
              ing.itemId(),
              def != null ? def.displayName() : ing.itemId(),
              def != null ? def.spriteId() : ing.itemId(),
              ing.quantity()
          );
        })
        .toList();
    ItemDefinition outputDef = itemRegistry.findById(recipe.outputItemId()).orElse(null);
    return new RecipeSummaryPacket(
        recipe.id(),
        recipe.displayName(),
        recipe.requiredStationType(),
        recipe.requiredStationTier(),
        ingredientPackets,
        recipe.outputItemId(),
        outputDef != null ? outputDef.displayName() : recipe.outputItemId(),
        outputDef != null ? outputDef.spriteId() : recipe.outputItemId(),
        recipe.outputQuantity()
    );
  }
}
