package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.faction.FactionRegistry;

import java.util.Objects;

public class TargetingPolicy {

  private final FactionRegistry factionRegistry;

  public TargetingPolicy(FactionRegistry factionRegistry) {this.factionRegistry = factionRegistry;}

  public boolean isAllowedToHurt(Actor actor, Actor target) {
    return actor != null && isAllowedToHurt(actor.id, actor.factions, actor.mapId, target);
  }

  public boolean isAllowedToHurt(
      String attackerId,
      FactionMembership attackerFactions,
      String sourceMapId,
      Actor target
  ) {
    if (target == null || !target.isAlive()) {
      return false;
    }
    if (Objects.equals(attackerId, target.id)) {
      return false;
    }
    if (!Objects.equals(sourceMapId, target.mapId)) {
      return false;
    }
    return factionRegistry.isAllowedToHurt(attackerFactions, target.factions);
  }

  public boolean canExplicitlyTarget(Actor actor, Actor target) {
    return actor != null && target != null && actor != target;
  }
}
