package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.profile.HarvestableProfile;

import java.util.Objects;

public class PropHarvestHandler {

  private final PropToolEvaluator toolEvaluator;
  private final PropYieldDropper yieldDropper;

  public PropHarvestHandler(PropToolEvaluator toolEvaluator, PropYieldDropper yieldDropper) {
    this.toolEvaluator = Objects.requireNonNull(toolEvaluator);
    this.yieldDropper = Objects.requireNonNull(yieldDropper);
  }

  public boolean harvest(GameState gameState, Actor actor, Prop prop, long nowMs) {
    HarvestableProfile profile = prop.definition().harvestableProfile();
    if (profile == null || !prop.isActive()) {
      return false;
    }

    PropToolEvaluator.ToolEvaluation toolResult =
        toolEvaluator.evaluate(gameState, actor, profile.toolRequirement());
    if (!toolResult.allowed()) {
      return false;
    }

    float multiplier = toolResult.bonusApplied()
        ? profile.toolRequirement().enhancementYieldMultiplier()
        : 1f;

    yieldDropper.distributeYields(
        gameState,
        actor,
        prop,
        profile.yields(),
        multiplier,
        profile.grantDirectlyToInventory(),
        nowMs
    );

    prop.consumeCharge(profile.depletionProfile(), nowMs);
    return true;
  }
}
