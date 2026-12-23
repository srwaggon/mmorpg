package com.github.srwaggon.mmorpg.simulation;

public class PeriodicTask {
  private final long intervalMs;
  private final Runnable action;
  private long lastExecutionMs;

  public PeriodicTask(long intervalMs, long initialTimestampMs, Runnable action) {
    this.intervalMs = intervalMs;
    this.lastExecutionMs = initialTimestampMs;
    this.action = action;
  }

  public void update(long nowMs) {
    if (nowMs - lastExecutionMs > intervalMs) {
      lastExecutionMs = nowMs;
      action.run();
    }
  }
}
