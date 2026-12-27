package com.github.srwaggon.mmorpg.command;

import java.util.List;

public record CommandMetadata(
    String primaryName,
    List<String> aliases,
    String usage,
    String description
) {
  public CommandMetadata(String primaryName, String usage, String description) {
    this(primaryName, List.of(), usage, description);
  }

  public boolean matches(String candidateName) {
    if (candidateName == null) {
      return false;
    }
    String normalized = candidateName.toLowerCase();
    return primaryName.equals(normalized) || aliases.contains(normalized);
  }
}
