package com.github.srwaggon.mmorpg.prop.harvest;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.prop.Prop;
import com.github.srwaggon.mmorpg.prop.interaction.PropInteractionBehavior;

public class HarvestInteractionBehavior implements PropInteractionBehavior {

  private final PropHarvestHandler harvestHandler;

  public HarvestInteractionBehavior(
      PropHarvestHandler harvestHandler
  ) {
    this.harvestHandler = harvestHandler;
  }

  @Override
  public boolean supports(Prop prop) {
    return prop.definition().harvestableProfile() != null;
  }

  @Override
  public boolean interact(GameState gameState, Actor actor, Prop prop, long nowMs) {
    return harvestHandler.harvest(gameState, actor, prop, nowMs);
  }
}
