package com.github.srwaggon.mmorpg.simulation.time;

import com.github.srwaggon.mmorpg.world.GameState;

@FunctionalInterface
public interface TickTask {
  void run(GameState gameState, float deltaSeconds, long nowMs);
}
