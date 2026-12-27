package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

public interface AttackResolver {
  void resolve(GameState gameState, Actor attacker, CardinalDirection direction, long nowMs);
}
