package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;

public interface PropInteractionBehavior {

  boolean supports(Prop prop);

  boolean interact(GameState gameState, Actor actor, Prop prop, long nowMs);
}
