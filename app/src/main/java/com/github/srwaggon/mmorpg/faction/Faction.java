package com.github.srwaggon.mmorpg.faction;

import java.util.Set;

public record Faction(
    String id,
    String displayName,
    Set<String> hostileFactionIds
) {
  public Faction {
    hostileFactionIds = hostileFactionIds == null ? Set.of() : Set.copyOf(hostileFactionIds);
  }
}
