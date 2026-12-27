package com.github.srwaggon.mmorpg.item.loot;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class LootDropSpawner {

  private static final float SCATTER_RADIUS_PIXELS = 12f;

  private final ItemRegistry itemRegistry;

  public LootDropSpawner(ItemRegistry itemRegistry) {
    this.itemRegistry = itemRegistry;
  }

  public void spawnDropsFor(GameState gameState, Actor defeatedActor, long nowMs) {
    if (defeatedActor == null || defeatedActor.lootTable == null) {
      return;
    }

    ThreadLocalRandom random = ThreadLocalRandom.current();
    List<ItemStack> drops = defeatedActor.lootTable.rollDrops(itemRegistry, random);
    for (ItemStack stack : drops) {
      float offsetX = random.nextFloat(-SCATTER_RADIUS_PIXELS, SCATTER_RADIUS_PIXELS);
      float offsetY = random.nextFloat(-SCATTER_RADIUS_PIXELS, SCATTER_RADIUS_PIXELS);
      String groundItemId = Identities.newUnique("ground-item-", "");
      GroundItem groundItem = new GroundItem(
          groundItemId,
          defeatedActor.mapId,
          defeatedActor.centerX() + offsetX,
          defeatedActor.centerY() + offsetY,
          stack,
          nowMs,
          nowMs + GroundItem.DEFAULT_DESPAWN_MS
      );
      gameState.addGroundItem(groundItem);
    }
  }
}
