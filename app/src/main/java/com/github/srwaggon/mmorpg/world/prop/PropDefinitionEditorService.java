package com.github.srwaggon.mmorpg.world.prop;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.lifecycle.PropContainerInitializer;

import java.util.Objects;

public class PropDefinitionEditorService {

  private final Repository<PropDefinition, String> propRepository;
  private final PropRegistry propRegistry;
  private final PropContainerInitializer propContainerInitializer;

  public PropDefinitionEditorService(
      Repository<PropDefinition, String> propRepository,
      PropRegistry propRegistry,
      PropContainerInitializer propContainerInitializer
  ) {
    this.propRepository = Objects.requireNonNull(propRepository);
    this.propRegistry = Objects.requireNonNull(propRegistry);
    this.propContainerInitializer = Objects.requireNonNull(propContainerInitializer);
  }

  public void saveDefinition(GameState gameState, PropDefinition definition) {
    if (definition == null || definition.id().isBlank() || definition.displayName().isBlank()) {
      return;
    }

    PropDefinition saved = propRepository.save(definition);
    propRegistry.register(saved);

    for (TileMap tileMap : gameState.maps()) {
      tileMap.refreshPropsForDefinition(saved);
      for (Prop prop : tileMap.props()) {
        if (prop.definition().id().equals(saved.id())) {
          propContainerInitializer.populateInitialItems(prop);
        }
      }
    }

    gameState.emitPropDefinitionsUpdated(
        new PropDefinitionsUpdatedEvent(propRegistry.allDefinitions())
    );
  }
}
