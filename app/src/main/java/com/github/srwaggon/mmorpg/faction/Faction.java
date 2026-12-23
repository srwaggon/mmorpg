package com.github.srwaggon.mmorpg.faction;

import com.github.srwaggon.mmorpg.persistence.Identifiable;

import java.util.Set;

public class Faction implements Identifiable<String> {

  private String id;
  private String displayName;
  private Set<String> hostileFactionIds = Set.of();

  public Faction() {}

  @Override
  public String getId() { return id; }

  @Override
  public void setId(String id) { this.id = id; }

  public String getDisplayName() { return displayName; }
  public void setDisplayName(String displayName) { this.displayName = displayName; }

  public Set<String> getHostileFactionIds() { return hostileFactionIds; }
  public void setHostileFactionIds(Set<String> hostileFactionIds) {
    this.hostileFactionIds = hostileFactionIds != null ? hostileFactionIds : Set.of();
  }

}
