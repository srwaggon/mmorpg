package com.github.srwaggon.mmorpg.world.prop.container;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionConstraintEvaluator;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionService;
import com.github.srwaggon.mmorpg.world.prop.container.net.TransferContainerItemInputPacket;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.persistence.PropContainerPersistenceService;

import java.util.Objects;
import java.util.Optional;

public class PropContainerService {

  private final PropInteractionConstraintEvaluator constraintEvaluator;
  private final PropSessionService sessionService;
  private final PropContainerPersistenceService persistenceService;

  public PropContainerService(
      PropInteractionConstraintEvaluator constraintEvaluator,
      PropSessionService sessionService,
      PropContainerPersistenceService persistenceService
  ) {
    this.constraintEvaluator = Objects.requireNonNull(constraintEvaluator);
    this.sessionService = Objects.requireNonNull(sessionService);
    this.persistenceService = persistenceService;
  }

  public void transfer(GameState gameState, Actor actor, TransferContainerItemInputPacket packet) {
    if (actor == null || !actor.isAlive() || actor.mapId == null) {
      return;
    }
    if (!Objects.equals(actor.openContainerPropId, packet.propId())) {
      return;
    }

    Optional<Prop> propOptional = gameState.getMap(actor.mapId)
        .flatMap(tileMap -> tileMap.findPropById(packet.propId()));
    if (propOptional.isEmpty()) {
      sessionService.closeContainer(actor);
      return;
    }

    Prop prop = propOptional.get();
    ContainerProfile profile = prop.definition().containerProfile();
    Optional<Inventory> containerOptional = prop.containerInventory();
    if (profile == null || containerOptional.isEmpty() || !constraintEvaluator.canInteract(actor, prop)) {
      sessionService.closeContainer(actor);
      return;
    }

    Inventory container = containerOptional.get();
    boolean changed = switch (packet.direction()) {
      case WITHIN_CONTAINER -> transferWithinContainer(container, packet.fromSlotIndex(), packet.toSlotIndex(), packet.quantity());
      case PLAYER_TO_CONTAINER -> profile.allowDeposits()
          && transferBetween(actor, actor.inventory, container, packet.fromSlotIndex(), packet.toSlotIndex(), packet.quantity(), true);
      case CONTAINER_TO_PLAYER -> transferBetween(actor, container, actor.inventory, packet.fromSlotIndex(), packet.toSlotIndex(), packet.quantity(), false);
    };

    if (changed) {
      actor.inventoryDirty = true;
      persistenceService.saveProp(prop);
      sessionService.broadcastContainerSnapshotToViewers(gameState, prop);
    }
  }

  private boolean transferWithinContainer(Inventory container, int fromSlot, Integer toSlot, Integer requestedQuantity) {
    if (toSlot == null) {
      return false;
    }
    return container.moveOrMergeSlot(fromSlot, toSlot, requestedQuantity);
  }

  private boolean transferBetween(
      Actor actor,
      Inventory source,
      Inventory destination,
      int fromSlot,
      Integer toSlot,
      Integer requestedQuantity,
      boolean sourceIsPlayerInventory
  ) {
    if (fromSlot < 0 || fromSlot >= source.capacity()) {
      return false;
    }
    if (sourceIsPlayerInventory && actor.equipment.isInventorySlotEquipped(fromSlot)) {
      return false;
    }

    Optional<ItemStack> sourceOptional = source.itemAt(fromSlot);
    if (sourceOptional.isEmpty()) {
      return false;
    }

    ItemStack sourceStack = sourceOptional.get();
    int moveQuantity = requestedQuantity == null
        ? sourceStack.quantity()
        : Math.clamp(requestedQuantity, 1, sourceStack.quantity());

    if (toSlot == null) {
      int leftover = destination.addItem(sourceStack.item(), moveQuantity);
      int moved = moveQuantity - leftover;
      if (moved <= 0) {
        return false;
      }
      updateSourceAfterRemoval(source, fromSlot, sourceStack, moved);
      return true;
    }

    if (toSlot < 0 || toSlot >= destination.capacity()) {
      return false;
    }

    Optional<ItemStack> destOptional = destination.itemAt(toSlot);
    if (destOptional.isEmpty()) {
      destination.setSlot(toSlot, sourceStack.withQuantity(moveQuantity));
      updateSourceAfterRemoval(source, fromSlot, sourceStack, moveQuantity);
      return true;
    }

    ItemStack destStack = destOptional.get();
    if (sourceStack.item().isStackable()
        && sourceStack.item().id().equals(destStack.item().id())
        && destStack.quantity() < sourceStack.item().maximumStackSize()) {
      int space = sourceStack.item().maximumStackSize() - destStack.quantity();
      int moved = Math.min(space, moveQuantity);
      if (moved <= 0) {
        return false;
      }
      destination.setSlot(toSlot, destStack.withQuantity(destStack.quantity() + moved));
      updateSourceAfterRemoval(source, fromSlot, sourceStack, moved);
      return true;
    }

    // Full-stack swap between player inventory and container slot
    if (moveQuantity == sourceStack.quantity()
        && (!(!sourceIsPlayerInventory && actor.equipment.isInventorySlotEquipped(toSlot)))) {
      destination.setSlot(toSlot, sourceStack);
      source.setSlot(fromSlot, destStack);
      return true;
    }

    return false;
  }

  private void updateSourceAfterRemoval(Inventory source, int fromSlot, ItemStack sourceStack, int removedAmount) {
    int remaining = sourceStack.quantity() - removedAmount;
    if (remaining <= 0) {
      source.removeSlot(fromSlot);
    } else {
      source.setSlot(fromSlot, sourceStack.withQuantity(remaining));
    }
  }
}
