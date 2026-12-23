package com.github.srwaggon.mmorpg.actor.controller;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;

@FunctionalInterface
public interface ActorController {
  void update(GameState gameState, Actor actor, long nowMs);
}
