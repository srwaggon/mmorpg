package com.github.srwaggon.mmorpg.crafting;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionConstraintEvaluator;
import com.github.srwaggon.mmorpg.world.prop.station.StationProfile;

import org.jspecify.annotations.Nullable;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CraftingService {

  private final RecipeRegistry recipeRegistry;
  private final ItemRegistry itemRegistry;
  private final PropInteractionConstraintEvaluator constraintEvaluator;
  private final ChatService chatService;
  private final Clock clock;

  public CraftingService(
      RecipeRegistry recipeRegistry,
      ItemRegistry itemRegistry,
      PropInteractionConstraintEvaluator constraintEvaluator,
      ChatService chatService,
      Clock clock
  ) {
    this.recipeRegistry = Objects.requireNonNull(recipeRegistry);
    this.itemRegistry = Objects.requireNonNull(itemRegistry);
    this.constraintEvaluator = Objects.requireNonNull(constraintEvaluator);
    this.chatService = Objects.requireNonNull(chatService);
    this.clock = clock;
  }

  public boolean craft(
      GameState gameState,
      Actor actor,
      String recipeId,
      @Nullable String stationPropId
  ) {
    if (actor == null || !actor.isAlive()) {
      return false;
    }

    Optional<RecipeDefinition> recipeOptional = recipeRegistry.findById(recipeId);
    if (recipeOptional.isEmpty()) {
      chatService.sendSystemToActor(gameState, actor, "Unknown recipe.");
      return false;
    }

    RecipeDefinition recipe = recipeOptional.get();
    if (!validateStationRequirement(gameState, actor, recipe, stationPropId)) {
      return false;
    }

    Optional<ItemDefinition> outputItemOptional = itemRegistry.findById(recipe.outputItemId());
    if (outputItemOptional.isEmpty()) {
      chatService.sendSystemToActor(gameState, actor, "Recipe output item does not exist.");
      return false;
    }

    if (!hasAllIngredients(actor.inventory, recipe.ingredients())) {
      chatService.sendSystemToActor(gameState, actor, "Missing required ingredients.");
      return false;
    }

    consumeIngredients(actor.inventory, recipe.ingredients());
    grantOutput(gameState, actor, outputItemOptional.get(), recipe.outputQuantity());
    actor.inventoryDirty = true;

    String qtyLabel = recipe.outputQuantity() > 1 ? recipe.outputQuantity() + "x " : "";
    chatService.sendSystemToActor(
        gameState,
        actor,
        "Crafted " + qtyLabel + outputItemOptional.get().displayName() + "."
    );
    return true;
  }

  private boolean validateStationRequirement(
      GameState gameState,
      Actor actor,
      RecipeDefinition recipe,
      @Nullable String stationPropId
  ) {
    if (recipe.isHandCraftable()) {
      return true;
    }

    String resolvedPropId = (stationPropId != null && !stationPropId.isBlank())
        ? stationPropId.trim()
        : actor.activeStationPropId;

    if (resolvedPropId == null) {
      chatService.sendSystemToActor(
          gameState,
          actor,
          "Requires a " + recipe.requiredStationType() + " (Tier " + recipe.requiredStationTier() + ")."
      );
      return false;
    }

    Optional<TileMap> mapOptional = gameState.getMap(actor.mapId);
    Optional<Prop> propOptional = mapOptional.flatMap(map -> map.findPropById(resolvedPropId));
    if (propOptional.isEmpty()) {
      chatService.sendSystemToActor(gameState, actor, "Crafting station is no longer available.");
      return false;
    }

    Prop stationProp = propOptional.get();
    if (!constraintEvaluator.canInteract(actor, stationProp)) {
      chatService.sendSystemToActor(gameState, actor, "Move closer to the crafting station.");
      return false;
    }

    StationProfile station = stationProp.definition().stationProfile();
    if (station == null
        || !station.stationType().equalsIgnoreCase(recipe.requiredStationType())
        || station.tier() < recipe.requiredStationTier()) {
      chatService.sendSystemToActor(
          gameState,
          actor,
          "Requires a " + recipe.requiredStationType() + " (Tier " + recipe.requiredStationTier() + ")."
      );
      return false;
    }

    return true;
  }

  private boolean hasAllIngredients(Inventory inventory, List<RecipeIngredient> ingredients) {
    for (RecipeIngredient ingredient : ingredients) {
      if (countItem(inventory, ingredient.itemId()) < ingredient.quantity()) {
        return false;
      }
    }
    return true;
  }

  private int countItem(Inventory inventory, String itemId) {
    int total = 0;
    for (ItemStack stack : inventory.slotsSnapshot()) {
      if (stack != null && stack.item().id().equals(itemId)) {
        total += stack.quantity();
      }
    }
    return total;
  }

  private void consumeIngredients(Inventory inventory, List<RecipeIngredient> ingredients) {
    for (RecipeIngredient ingredient : ingredients) {
      int remaining = ingredient.quantity();
      List<ItemStack> slots = inventory.slotsSnapshot();
      for (int index = 0; index < slots.size() && remaining > 0; index++) {
        ItemStack stack = slots.get(index);
        if (stack == null || !stack.item().id().equals(ingredient.itemId())) {
          continue;
        }
        int take = Math.min(remaining, stack.quantity());
        int leftover = stack.quantity() - take;
        if (leftover <= 0) {
          inventory.removeSlot(index);
        } else {
          inventory.setSlot(index, stack.withQuantity(leftover));
        }
        remaining -= take;
      }
    }
  }

  private void grantOutput(
      GameState gameState,
      Actor actor,
      ItemDefinition outputItem,
      int outputQuantity
  ) {
    int overflow = actor.inventory.addItem(outputItem, outputQuantity);
    if (overflow > 0) {
      float dropX = actor.x + actor.width / 2f;
      float dropY = actor.y + actor.height / 2f;
      long nowMs = clock.millis();
      GroundItem groundItem = new GroundItem(
          Identities.newUnique("ground-", ""),
          actor.mapId,
          dropX,
          dropY,
          new ItemStack(outputItem, overflow),
          nowMs,
          nowMs + GroundItem.DEFAULT_DESPAWN_MS
      );
      gameState.addGroundItem(groundItem);
    }
  }
}
