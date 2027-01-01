package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Knockback;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

import org.jetbrains.annotations.Nullable;

public class CombatHit {

  private final CombatDefeatResolver combatDefeatResolver;
  private final DamageMitigationResolver damageMitigationResolver;
  private final AttackCooldownResolver attackCooldownResolver;

  public CombatHit(
      AttackCooldownResolver attackCooldownResolver,
      DamageMitigationResolver damageMitigationResolver,
      CombatDefeatResolver combatDefeatResolver
  ) {
    this.combatDefeatResolver = combatDefeatResolver;
    this.damageMitigationResolver = damageMitigationResolver;
    this.attackCooldownResolver = attackCooldownResolver;
  }

  public void apply(
      GameState gameState,
      @Nullable Actor attacker,
      Actor target,
      CardinalDirection direction,
      int rawDamage,
      DamageType damageType,
      long nowMs
  ) {
    apply(gameState, attacker, target, direction, rawDamage, damageType, false, true, nowMs);
  }

  public void apply(
      GameState gameState,
      @Nullable Actor attacker,
      Actor target,
      @Nullable CardinalDirection direction,
      int rawDamage,
      DamageType damageType,
      boolean bypassMitigation,
      boolean applyKnockback,
      long nowMs
  ) {
    if (!target.isAlive() || rawDamage <= 0) {
      return;
    }

    int finalDamage;
    if (bypassMitigation) {
      finalDamage = rawDamage;
    } else {
      DamageMitigationResolver.MitigationOutcome outcome =
          damageMitigationResolver.mitigate(target, direction, rawDamage, damageType, nowMs);

      if (outcome.parried()) {
        float baseCooldownMs = attackCooldownResolver.effectiveAttackCooldownMs(target);
        target.applyParryHaste(baseCooldownMs, nowMs);
        gameState.emit(new AttackParriedEvent(target.mapId, target.id, target.centerX(), target.y));
      } else if (outcome.blocked()) {
        gameState.emit(new AttackBlockedEvent(target.mapId, target.id, target.centerX(), target.y));
      }
      finalDamage = outcome.finalDamage();
    }

    target.hitPoints = Math.max(0, target.hitPoints - finalDamage);
    gameState.emit(new DamageDealtEvent(target.mapId, target.id, finalDamage, target.centerX(), target.y));

    if (attacker != null && attacker != target && target.isAlive()) {
      target.threatTable.recordThreat(attacker.id, Math.max(1, finalDamage));
    }

    if (applyKnockback && direction != null) {
      Knockback.apply(target, direction, gameState);
    }

    if (!target.isAlive()) {
      combatDefeatResolver.resolve(gameState, target, nowMs);
    }
  }
}
