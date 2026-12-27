package com.github.srwaggon.mmorpg.item.ground;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.utility.Distance;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Comparator;
import java.util.Optional;

public class GroundItemPickupService {

  public static final float PICKUP_RANGE_PIXELS = 48f;

  public boolean tryPickup(GameState gameState, Actor actor, String requestedGroundItemId) {
    if (actor == null || !actor.isAlive() || actor.mapId == null) {
      return false;
    }

    Optional<GroundItem> candidateOptional = requestedGroundItemId != null
        ? findSpecificInRange(gameState, actor, requestedGroundItemId)
        : findNearestInRange(gameState, actor);

    if (candidateOptional.isEmpty()) {
      return false;
    }

    Optional<GroundItem> removedOptional = gameState.removeGroundItem(candidateOptional.get().id());
    if (removedOptional.isEmpty()) {
      return false;
    }

    GroundItem groundItem = removedOptional.get();
    int leftoverQuantity = actor.inventory.addItem(groundItem.stack().item(), groundItem.stack().quantity());
    if (leftoverQuantity > 0) {
      ItemStack remainingStack = new ItemStack(groundItem.stack().item(), leftoverQuantity);
      gameState.addGroundItem(new GroundItem(
          groundItem.id(),
          groundItem.mapId(),
          groundItem.x(),
          groundItem.y(),
          remainingStack,
          groundItem.spawnedAtMs(),
          groundItem.expiresAtMs()
      ));
    }
    boolean success = leftoverQuantity < groundItem.stack().quantity();
    actor.inventoryDirty = true;
    return success;
  }

  private Optional<GroundItem> findSpecificInRange(GameState gameState, Actor actor, String groundItemId) {
    return gameState.findGroundItem(groundItemId)
        .filter(item -> actor.mapId.equals(item.mapId()))
        .filter(item -> isWithinPickupRange(actor, item));
  }

  private Optional<GroundItem> findNearestInRange(GameState gameState, Actor actor) {
    return gameState.groundItemsOnMap(actor.mapId).stream()
        .filter(item -> isWithinPickupRange(actor, item))
        .min(Comparator.comparingDouble(item -> Distance.between(actor.centerX(), actor.centerY(), item.x(), item.y())));
  }

  private boolean isWithinPickupRange(Actor actor, GroundItem item) {
    return Distance.between(actor.centerX(), actor.centerY(), item.x(), item.y()) <= PICKUP_RANGE_PIXELS;
  }
}
