package com.github.srwaggon.mmorpg.world.prop.destruct;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.combat.DamageDealtEvent;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.harvest.PropToolEvaluator;
import com.github.srwaggon.mmorpg.world.prop.harvest.PropYieldDropper;

import java.util.Objects;

public class PropDestructibleHandler {

  private final PropToolEvaluator toolEvaluator;
  private final PropYieldDropper yieldDropper;

  public PropDestructibleHandler(PropToolEvaluator toolEvaluator, PropYieldDropper yieldDropper) {
    this.toolEvaluator = Objects.requireNonNull(toolEvaluator);
    this.yieldDropper = Objects.requireNonNull(yieldDropper);
  }

  public boolean damage(GameState gameState, Actor attacker, Prop prop, int rawDamage, long nowMs) {
    DestructibleProfile profile = prop.definition().destructibleProfile();
    if (profile == null || !prop.isActive()) {
      return false;
    }

    PropToolEvaluator.ToolEvaluation toolResult =
        toolEvaluator.evaluate(gameState, attacker, profile.toolRequirement());
    if (!toolResult.allowed()) {
      return false;
    }

    int appliedDamage = Math.max(1, rawDamage);
    gameState.emit(new DamageDealtEvent(prop.mapId(), prop.id(), appliedDamage, prop.x(), prop.y() - 8f));

    boolean destroyed = prop.applyDamage(appliedDamage, profile.depletionProfile(), nowMs);
    if (destroyed) {
      float multiplier = toolResult.bonusApplied()
          ? profile.toolRequirement().enhancementYieldMultiplier()
          : 1f;
      yieldDropper.distributeYields(
          gameState,
          attacker,
          prop,
          profile.drops(),
          multiplier,
          false,
          nowMs
      );
    }
    return true;
  }
}
