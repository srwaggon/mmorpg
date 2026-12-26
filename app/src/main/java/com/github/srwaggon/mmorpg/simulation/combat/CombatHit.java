package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Knockback;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

import static com.github.srwaggon.mmorpg.net.Packet.*;

public class CombatHit {
  private final CombatDefeatResolver combatDefeatResolver;

  public CombatHit(
      CombatDefeatResolver combatDefeatResolver
  ) {
    this.combatDefeatResolver = combatDefeatResolver;
  }

  public void apply(
      GameState gameState,
      Actor target,
      CardinalDirection direction,
      int damage,
      DamageType damageType,
      long nowMs
  ) {
    if (!target.isAlive()) {
      return;
    }
    target.hitPoints = Math.max(0, target.hitPoints - damage);
    gameState.emit(new DamageEvent(target.mapId, target.id, damage, target.centerX(), target.y));

    Knockback.apply(target, direction, gameState);

    if (!target.isAlive()) {
      combatDefeatResolver.resolve(gameState, target, nowMs);
    }
  }
}
