package com.github.srwaggon.mmorpg.item.inventory;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemType;
import com.github.srwaggon.mmorpg.item.PlacePropProfile;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.PropPlacementService;

import java.util.Optional;

public class InventoryActionService {

  private static final int DEFAULT_SALVE_HEAL_AMOUNT = 25;
  private final PropPlacementService propPlacementService;
  private final ChatService chatService;

  public InventoryActionService(
      PropPlacementService propPlacementService,
      ChatService chatService
  ) {
    this.propPlacementService = propPlacementService;
    this.chatService = chatService;
  }

  public void equipFromSlot(Actor actor, int slotIndex) {
    if (actor == null || !actor.isAlive()) {
      return;
    }
    if (actor.equipment.equipFromInventory(actor.inventory, slotIndex)) {
      actor.inventoryDirty = true;
    }
  }

  public void unequipSlot(Actor actor, EquipmentSlot slot) {
    if (actor == null || !actor.isAlive() || slot == null) {
      return;
    }
    if (actor.equipment.unequipToInventory(slot, actor.inventory)) {
      actor.inventoryDirty = true;
    }
  }

  public void useSlot(GameState gameState, Actor actor, int slotIndex, long nowMs) {
    if (actor == null || !actor.isAlive()) {
      return;
    }
    Optional<ItemStack> stackOptional = actor.inventory.itemAt(slotIndex);
    if (stackOptional.isEmpty()) {
      return;
    }

    ItemStack stack = stackOptional.get();
    ItemDefinition definition = stack.item();
    if (definition.isEquippable()) {
      equipFromSlot(actor, slotIndex);
      return;
    }

    PlacePropProfile placePropProfile = definition.placePropProfile();
    if (placePropProfile != null) {
      PropPlacementService.PlacementResult placementResult = propPlacementService.tryPlaceInFrontOf(
          gameState,
          actor,
          placePropProfile.placementDistancePixels(),
          placePropProfile.toRequest(actor.id),
          nowMs
      );
      switch (placementResult) {
        case PropPlacementService.PlacementResult.Placed ignored -> consumeOneFromSlot(actor, slotIndex, stack);
        case PropPlacementService.PlacementResult.Rejected(String reason) ->
            chatService.sendSystemToActor(gameState, actor, reason);
      }
      return;
    }

    if (definition.type() == ItemType.CONSUMABLE && actor.hitPoints < actor.hitPointsMaximum) {
      actor.hitPoints = Math.min(actor.hitPointsMaximum, actor.hitPoints + DEFAULT_SALVE_HEAL_AMOUNT);
      consumeOneFromSlot(actor, slotIndex, stack);
    }
  }

  private void consumeOneFromSlot(Actor actor, int slotIndex, ItemStack stack) {
    if (stack.quantity() <= 1) {
      actor.inventory.removeSlot(slotIndex);
      actor.equipment.onInventorySlotCleared(slotIndex);
    } else {
      actor.inventory.setSlot(slotIndex, stack.withQuantity(stack.quantity() - 1));
    }
    actor.inventoryDirty = true;
  }


  public void moveSlot(Actor actor, int fromSlotIndex, int toSlotIndex, Integer quantity) {
    if (actor == null || !actor.isAlive()) {
      return;
    }
    int sourceQuantityBefore = actor.inventory.itemAt(fromSlotIndex)
        .map(ItemStack::quantity)
        .orElse(0);
    boolean isFullStackMove = quantity == null || quantity >= sourceQuantityBefore;

    if (actor.inventory.moveOrMergeSlot(fromSlotIndex, toSlotIndex, quantity)) {
      if (isFullStackMove) {
        actor.equipment.onInventorySlotsSwapped(fromSlotIndex, toSlotIndex);
      }
      actor.inventoryDirty = true;
    }
  }

  public void dropFromSlot(GameState gameState, Actor actor, int slotIndex, int requestedQuantity, long nowMs) {
    if (actor == null || !actor.isAlive() || actor.mapId == null) {
      return;
    }
    Optional<ItemStack> stackOptional = actor.inventory.itemAt(slotIndex);
    if (stackOptional.isEmpty()) {
      return;
    }

    ItemStack stack = stackOptional.get();
    int dropQuantity = Math.clamp(requestedQuantity, 1, stack.quantity());
    if (dropQuantity == stack.quantity()) {
      actor.inventory.removeSlot(slotIndex);
      actor.equipment.onInventorySlotCleared(slotIndex);
    } else {
      actor.inventory.setSlot(slotIndex, stack.withQuantity(stack.quantity() - dropQuantity));
    }

    GroundItem dropped = new GroundItem(
        Identities.newUnique("ground-item-", ""),
        actor.mapId,
        actor.centerX(),
        actor.centerY(),
        new ItemStack(stack.item(), dropQuantity),
        nowMs,
        nowMs + GroundItem.DEFAULT_DESPAWN_MS
    );
    gameState.addGroundItem(dropped);
    actor.inventoryDirty = true;
  }

  public void moveSlot(Actor actor, int fromSlotIndex, int toSlotIndex) {
    if (actor == null || !actor.isAlive()) {
      return;
    }
    if (actor.inventory.moveOrMergeSlot(fromSlotIndex, toSlotIndex)) {
      actor.equipment.onInventorySlotsSwapped(fromSlotIndex, toSlotIndex);
      actor.inventoryDirty = true;
    }
  }

}
