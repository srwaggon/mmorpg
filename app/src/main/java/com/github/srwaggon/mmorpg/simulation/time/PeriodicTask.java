package com.github.srwaggon.mmorpg.simulation.time;

import com.github.srwaggon.mmorpg.world.GameState;

public class PeriodicTask implements TickTask {
  private final long intervalMs;
  private final TickTask delegate;
  private long lastExecutionMs;

  public PeriodicTask(long intervalMs, long initialTimestampMs, TickTask delegate) {
    this.intervalMs = intervalMs;
    this.lastExecutionMs = initialTimestampMs;
    this.delegate = delegate;
  }

  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    if (nowMs - lastExecutionMs > intervalMs) {
      lastExecutionMs = nowMs;
      delegate.run(gameState, deltaSeconds, nowMs);
    }
  }
}
