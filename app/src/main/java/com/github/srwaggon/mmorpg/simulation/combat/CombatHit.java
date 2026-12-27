package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Knockback;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

import org.jetbrains.annotations.Nullable;

import static com.github.srwaggon.mmorpg.net.Packet.BlockEvent;
import static com.github.srwaggon.mmorpg.net.Packet.DamageEvent;
import static com.github.srwaggon.mmorpg.net.Packet.ParryEvent;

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
    if (!target.isAlive()) {
      return;
    }
    DamageMitigationResolver.MitigationOutcome outcome =
        damageMitigationResolver.mitigate(target, direction, rawDamage, damageType, nowMs);

    if (outcome.parried()) {
      float baseCooldownMs = attackCooldownResolver.effectiveAttackCooldownMs(target);
      target.applyParryHaste(baseCooldownMs, nowMs);
      gameState.emit(new ParryEvent(target.mapId, target.id, target.centerX(), target.y));
    } else if (outcome.blocked()) {
      gameState.emit(new BlockEvent(target.mapId, target.id, target.centerX(), target.y));
    }

    int finalDamage = outcome.finalDamage();
    target.hitPoints = Math.max(0, target.hitPoints - finalDamage);
    gameState.emit(new DamageEvent(target.mapId, target.id, finalDamage, target.centerX(), target.y));

    if (attacker != null && attacker != target && target.isAlive()) {
      target.threatTable.recordThreat(attacker.id, Math.max(1, finalDamage));
    }

    Knockback.apply(target, direction, gameState);

    if (!target.isAlive()) {
      combatDefeatResolver.resolve(gameState, target, nowMs);
    }
  }
}
