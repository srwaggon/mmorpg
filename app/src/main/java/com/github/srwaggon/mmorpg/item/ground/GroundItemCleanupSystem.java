package com.github.srwaggon.mmorpg.item.ground;

import com.github.srwaggon.mmorpg.simulation.time.TickTask;
import com.github.srwaggon.mmorpg.world.GameState;

public class GroundItemCleanupSystem implements TickTask {
  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    gameState.removeExpiredGroundItems(nowMs);
  }
}
