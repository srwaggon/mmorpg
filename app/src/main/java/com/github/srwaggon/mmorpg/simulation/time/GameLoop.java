package com.github.srwaggon.mmorpg.simulation.time;

import com.github.srwaggon.mmorpg.world.GameState;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

public class GameLoop {

  private final GameState gameState;
  private final Clock clock;
  private final float fixedDeltaSeconds;

  private final List<TickTask> tasks = new ArrayList<>();

  public GameLoop(
      GameState gameState,
      Clock clock,
      float tickRateMs
  ) {
    this.gameState = gameState;
    this.clock = clock;
    this.fixedDeltaSeconds = tickRateMs / 1000f;
  }

  public void tick() {
    long nowMs = clock.millis();

    tasks.forEach(task ->
        task.run(gameState, fixedDeltaSeconds, nowMs));
  }

  public GameLoop addTask(TickTask task) {
    tasks.add(task);
    return this;
  }

}
