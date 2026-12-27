package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.loot.LootDropSpawner;
import com.github.srwaggon.mmorpg.world.GameState;

public class CombatDefeatResolver {

  private final LootDropSpawner lootDropSpawner;

  public CombatDefeatResolver(
      LootDropSpawner lootDropSpawner
  ) {
    this.lootDropSpawner = lootDropSpawner;
  }

  public void resolve(GameState gameState, Actor actor, long nowMs) {
    lootDropSpawner.spawnDropsFor(gameState, actor, nowMs);
    actor.defeat(nowMs);
  }
}
