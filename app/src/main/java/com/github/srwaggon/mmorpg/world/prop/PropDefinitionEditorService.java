package com.github.srwaggon.mmorpg.world.prop;

import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.container.PropContainerInitializer;
import com.github.srwaggon.mmorpg.world.prop.persistence.PropContainerPersistenceService;

import java.util.List;
import java.util.Objects;

public class PropDefinitionEditorService {

  private final Repository<PropDefinition, String> propRepository;
  private final PropRegistry propRegistry;
  private final PropContainerInitializer propContainerInitializer;
  private PropContainerPersistenceService propContainerPersistenceService;

  public PropDefinitionEditorService(
      Repository<PropDefinition, String> propRepository,
      PropRegistry propRegistry,
      PropContainerInitializer propContainerInitializer,
      PropContainerPersistenceService propContainerPersistenceService
  ) {
    this.propRepository = Objects.requireNonNull(propRepository);
    this.propRegistry = Objects.requireNonNull(propRegistry);
    this.propContainerInitializer = Objects.requireNonNull(propContainerInitializer);
    this.propContainerPersistenceService = propContainerPersistenceService;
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

    gameState.emit(new PropDefinitionsUpdatedEvent(propRegistry.allDefinitions()));
  }

  public void deleteDefinition(GameState gameState, String definitionId) {
    if (definitionId == null || definitionId.isBlank()) {
      return;
    }
    String cleanId = definitionId.trim();
    propRepository.findById(cleanId).ifPresent(propRepository::delete);
    if (!propRegistry.remove(cleanId)) {
      return;
    }

    for (TileMap tileMap : gameState.maps()) {
      List<String> matchingPropIds = tileMap.props().stream()
          .filter(prop -> prop.definition().id().equals(cleanId))
          .map(Prop::id)
          .toList();
      for (String propId : matchingPropIds) {
        tileMap.removePropById(propId);
        propContainerPersistenceService.deleteSavedState(propId);
      }
    }

    gameState.emit(new PropDefinitionsUpdatedEvent(propRegistry.allDefinitions()));
  }

}
