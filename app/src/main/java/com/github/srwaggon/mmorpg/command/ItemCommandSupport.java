package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.GameState;

final class ItemCommandSupport {

  private ItemCommandSupport() {}

  static int parsePositiveQuantity(String rawQuantity) {
    try {
      int parsed = Integer.parseInt(rawQuantity);
      return parsed >= 1 ? parsed : -1;
    } catch (NumberFormatException exception) {
      return -1;
    }
  }

  static void spawnGroundStacksBeneath(
      GameState gameState,
      Actor actor,
      ItemDefinition item,
      int totalQuantity,
      long nowMs
  ) {
    int remaining = totalQuantity;
    while (remaining > 0) {
      int stackSize = Math.min(item.maximumStackSize(), remaining);
      remaining -= stackSize;

      GroundItem groundItem = new GroundItem(
          Identities.newUnique("ground-item-", ""),
          actor.mapId,
          actor.centerX(),
          actor.centerY(),
          new ItemStack(item, stackSize),
          nowMs,
          nowMs + GroundItem.DEFAULT_DESPAWN_MS
      );
      gameState.addGroundItem(groundItem);
    }
  }
}
