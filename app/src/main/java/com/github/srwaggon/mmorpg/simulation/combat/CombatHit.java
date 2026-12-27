package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Knockback;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

import static com.github.srwaggon.mmorpg.net.Packet.*;

public class CombatHit {

  private final CombatDefeatResolver combatDefeatResolver;
  private final DamageMitigationResolver damageMitigationResolver;

  public CombatHit(
      CombatDefeatResolver combatDefeatResolver,
      DamageMitigationResolver damageMitigationResolver
  ) {
    this.combatDefeatResolver = combatDefeatResolver;
    this.damageMitigationResolver = damageMitigationResolver;
  }

  public void apply(
      GameState gameState,
      Actor target,
      CardinalDirection direction,
      int rawDamage,
      DamageType damageType,
      long nowMs
  ) {
    if (!target.isAlive()) {
      return;
    }
    int finalDamage = damageMitigationResolver.mitigate(target, direction, rawDamage, damageType, nowMs);
    target.hitPoints = Math.max(0, target.hitPoints - finalDamage);
    gameState.emit(new DamageEvent(target.mapId, target.id, finalDamage, target.centerX(), target.y));

    Knockback.apply(target, direction, gameState);

    if (!target.isAlive()) {
      combatDefeatResolver.resolve(gameState, target, nowMs);
    }
  }
}
