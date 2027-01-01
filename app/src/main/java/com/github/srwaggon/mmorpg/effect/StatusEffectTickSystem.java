package com.github.srwaggon.mmorpg.effect;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.prop.Prop;
import com.github.srwaggon.mmorpg.simulation.time.TickTask;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.entity.EffectReceiver;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.util.Objects;

public class StatusEffectTickSystem implements TickTask {

  private final EffectApplier effectApplier;

  public StatusEffectTickSystem(EffectApplier effectApplier) {
    this.effectApplier = Objects.requireNonNull(effectApplier);
  }

  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    for (Actor actor : gameState.getLivingActors()) {
      tickReceiver(gameState, actor, nowMs);
    }
    for (TileMap tileMap : gameState.maps()) {
      for (Prop prop : tileMap.props()) {
        if (prop.canReceiveEffects() && !prop.activeEffects().isEmpty()) {
          tickReceiver(gameState, prop, nowMs);
        }
      }
    }
  }

  private void tickReceiver(GameState gameState, EffectReceiver receiver, long nowMs) {
    ActiveEffectContainer container = receiver.activeEffects();
    if (container.isEmpty()) {
      return;
    }
    for (ActiveStatusEffect readyEffect : container.advanceReadyTicks(nowMs)) {
      if (!receiver.canReceiveEffects()) {
        break;
      }
      Actor source = readyEffect.sourceActorId() != null
          ? gameState.findActor(readyEffect.sourceActorId()).orElse(null)
          : null;
      for (int stack = 0; stack < readyEffect.stacks(); stack++) {
        effectApplier.applyAll(
            gameState,
            source,
            receiver,
            null,
            receiver,
            readyEffect.definition().periodicEffects(),
            nowMs
        );
      }
    }
    container.removeExpired(nowMs);
  }
}
