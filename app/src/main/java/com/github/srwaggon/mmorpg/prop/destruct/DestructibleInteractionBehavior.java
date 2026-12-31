package com.github.srwaggon.mmorpg.prop.destruct;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.prop.Prop;
import com.github.srwaggon.mmorpg.prop.interaction.PropInteractionBehavior;

public class DestructibleInteractionBehavior implements PropInteractionBehavior {
  private final PropDestructibleHandler destructibleHandler;

  public DestructibleInteractionBehavior(
      PropDestructibleHandler destructibleHandler
  ) {
    this.destructibleHandler = destructibleHandler;
  }

  @Override
  public boolean supports(Prop prop) {
    return prop.definition().destructibleProfile() != null;
  }

  @Override
  public boolean interact(GameState gameState, Actor actor, Prop prop, long nowMs) {
    return destructibleHandler.damage(gameState, actor, prop, 1, nowMs);
  }
}
