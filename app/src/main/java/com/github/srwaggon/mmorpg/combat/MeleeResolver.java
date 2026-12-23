package com.github.srwaggon.mmorpg.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.Packet.SlashEvent;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

public class MeleeResolver {

  private final TargetingPolicy targetingPolicy;

  public MeleeResolver(
      TargetingPolicy targetingPolicy
  ) {
    this.targetingPolicy = targetingPolicy;
  }

  private static final float SLASH_HALF_ARC = (float) Math.toRadians(55);

  public void meleeAttack(GameState gameState, Actor attacker, CardinalDirection direction, int damage, long nowMs) {
    gameState.emit(new SlashEvent(
        attacker.id,
        attacker.mapId,
        attacker.centerX(),
        attacker.centerY(),
        direction.angleRadians,
        attacker.attackRangeMelee
    ));

    for (Actor target : gameState.actors()) {
      if (!attacker.onSameMapAs(target)) {
        continue;
      }
      if (target == attacker || !target.isAlive()) {
        continue;
      }
      if (!targetingPolicy.isAllowedToHurt(attacker, target)) {
        continue;
      }
      if (isHit(attacker, direction, target)) {
        attacker.targetActorId = target.id;
        CombatHit.apply(gameState, target, direction, damage, nowMs);
      }
    }
  }

  private boolean isHit(Actor attacker, CardinalDirection direction, Actor target) {
    return ConeGeometry.isWithinCone(
        attacker.centerX(),
        attacker.centerY(),
        direction.angleRadians,
        target.centerX(),
        target.centerY(),
        attacker.attackRangeMelee,
        SLASH_HALF_ARC
    );
  }

}
