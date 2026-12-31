package com.github.srwaggon.mmorpg.prop;

import java.util.List;

public record PropDefinitionsUpdatedEvent(
    List<PropDefinition> definitions
) {
  public PropDefinitionsUpdatedEvent {
    definitions = definitions == null ? List.of() : List.copyOf(definitions);
  }
}
