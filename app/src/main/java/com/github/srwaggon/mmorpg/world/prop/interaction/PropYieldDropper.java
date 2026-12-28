package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.profile.HarvestYield;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class PropYieldDropper {

  private final ItemRegistry itemRegistry;

  public PropYieldDropper(ItemRegistry itemRegistry) {
    this.itemRegistry = Objects.requireNonNull(itemRegistry);
  }

  public void distributeYields(
      GameState gameState,
      Actor actor,
      Prop prop,
      List<HarvestYield> yields,
      float quantityMultiplier,
      boolean grantDirectlyToInventory,
      long nowMs
  ) {
    ThreadLocalRandom random = ThreadLocalRandom.current();
    for (HarvestYield yield : yields) {
      if (random.nextFloat() > yield.dropChance()) {
        continue;
      }

      ItemDefinition item = itemRegistry.findById(yield.itemId()).orElse(null);
      if (item == null) {
        continue;
      }

      int baseQuantity = yield.minQuantity() == yield.maxQuantity()
          ? yield.minQuantity()
          : random.nextInt(yield.minQuantity(), yield.maxQuantity() + 1);
      int finalQuantity = Math.max(1, Math.round(baseQuantity * quantityMultiplier));

      int leftover = grantDirectlyToInventory
          ? actor.inventory.addItem(item, finalQuantity)
          : finalQuantity;

      if (leftover < finalQuantity) {
        actor.inventoryDirty = true;
      }

      if (leftover > 0) {
        spawnGroundStack(gameState, prop, item, leftover, nowMs);
      }
    }
  }

  private void spawnGroundStack(GameState gameState, Prop prop, ItemDefinition item, int quantity, long nowMs) {
    ThreadLocalRandom random = ThreadLocalRandom.current();
    float scatterX = prop.x() + random.nextFloat(-10f, 10f);
    float scatterY = prop.y() + random.nextFloat(-6f, 10f);
    gameState.addGroundItem(new GroundItem(
        "ground_" + UUID.randomUUID(),
        prop.mapId(),
        scatterX,
        scatterY,
        new ItemStack(item, quantity),
        nowMs,
        nowMs + GroundItem.DEFAULT_DESPAWN_MS
    ));
  }
}
