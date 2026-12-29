package com.github.srwaggon.mmorpg.world.prop;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Objects;

public class PropDefinitionEditorService {

  private final Repository<PropDefinition, String> propRepository;
  private final PropRegistry propRegistry;

  public PropDefinitionEditorService(
      Repository<PropDefinition, String> propRepository,
      PropRegistry propRegistry
  ) {
    this.propRepository = Objects.requireNonNull(propRepository);
    this.propRegistry = Objects.requireNonNull(propRegistry);
  }

  public void saveDefinition(GameState gameState, PropDefinition definition) {
    if (definition == null || definition.id().isBlank() || definition.displayName().isBlank()) {
      return;
    }

    PropDefinition saved = propRepository.save(definition);
    propRegistry.register(saved);

    gameState.emitPropDefinitionsUpdated(
        new PropDefinitionsUpdatedEvent(propRegistry.allDefinitions())
    );
  }
}
