package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

public class ThreatTable {

  private final Map<String, Integer> threatByActorId = new HashMap<>();

  public void recordThreat(String actorId, int amount) {
    if (actorId == null || actorId.isBlank() || amount <= 0) {
      return;
    }
    threatByActorId.merge(actorId, amount, Integer::sum);
  }

  public void remove(String actorId) {
    if (actorId != null) {
      threatByActorId.remove(actorId);
    }
  }

  public void clear() {
    threatByActorId.clear();
  }

  public boolean isEmpty() {
    return threatByActorId.isEmpty();
  }

  public Optional<Actor> resolveHighestThreatTarget(
      GameState gameState,
      Actor self,
      TargetingPolicy targetingPolicy
  ) {
    String bestActorId = null;
    int highestThreat = Integer.MIN_VALUE;
    Actor bestTarget = null;

    Iterator<Map.Entry<String, Integer>> iterator = threatByActorId.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<String, Integer> entry = iterator.next();
      Optional<Actor> candidateOptional = gameState.findActor(entry.getKey());
      if (candidateOptional.isEmpty()) {
        iterator.remove();
        continue;
      }
      Actor candidate = candidateOptional.get();
      if (!candidate.isAlive()
          || !self.onSameMapAs(candidate)
          || !targetingPolicy.isAllowedToHurt(self, candidate)) {
        iterator.remove();
        continue;
      }

      int threat = entry.getValue();
      if (threat > highestThreat
          || (threat == highestThreat && bestTarget != null && self.distance(candidate) < self.distance(bestTarget))) {
        highestThreat = threat;
        bestActorId = entry.getKey();
        bestTarget = candidate;
      }
    }

    return bestActorId != null ? Optional.of(bestTarget) : Optional.empty();
  }
}
