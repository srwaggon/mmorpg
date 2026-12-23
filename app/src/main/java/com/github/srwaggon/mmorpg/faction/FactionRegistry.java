package com.github.srwaggon.mmorpg.faction;

import com.github.srwaggon.mmorpg.persistence.Repository;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FactionRegistry {
  private final Map<String, Faction> factionsById = new ConcurrentHashMap<>();
  private final Repository<Faction, String> factionRepository;

  public FactionRegistry(Repository<Faction, String> factionRepository) {
    this.factionRepository = factionRepository;
    for (Faction faction : factionRepository.findAll()) {
      factionsById.put(faction.getId(), faction);
    }
  }

  public void registerOrUpdate(Faction faction) {
    factionRepository.save(faction);
    factionsById.put(faction.getId(), faction);
  }

  public boolean isAllowedToHurt(FactionMembership source, FactionMembership target) {
    return source != null
        && target != null
        && source.factionIds().stream().anyMatch(myFactionId ->
        target.factionIds().stream().anyMatch(theirFactionIds ->
            isAllowedToHurt(myFactionId, theirFactionIds)));
  }

  public boolean isAllowedToHurt(String sourceFactionId, String targetFactionId) {
    Faction source  = factionsById.get(sourceFactionId);
    return source != null && source.getHostileFactionIds().contains(targetFactionId);
  }

  public Collection<Faction> all() {
    return factionsById.values();
  }
}
