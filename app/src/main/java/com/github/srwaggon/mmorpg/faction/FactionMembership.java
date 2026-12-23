package com.github.srwaggon.mmorpg.faction;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public record FactionMembership(Set<String> factionIds) {
  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public FactionMembership(@JsonProperty("factions") Set<String> factionIds) {
    this.factionIds = (factionIds == null || factionIds.isEmpty())
        ? Set.of()
        : Set.copyOf(factionIds);
  }

  public static FactionMembership of(String... factionIds) {
    return new FactionMembership(new LinkedHashSet<>(Arrays.asList(factionIds)));
  }

  public static FactionMembership empty() {
    return new FactionMembership(Set.of());
  }

  @Override
  @JsonValue
  public Set<String> factionIds() {
    return factionIds;
  }

  public boolean contains(String faction) {
    return factionIds.contains(faction);
  }

  public FactionMembership withAdded(String factionId) {
    Set<String> updated = new LinkedHashSet<>(factionIds);
    updated.add(factionId);
    return new FactionMembership(updated);
  }

}
