package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.actor.ActorFactory;
import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.actor.ActorTemplate;
import com.github.srwaggon.mmorpg.persistence.Repository;

import java.util.Optional;

public class MapLoader {

  private final Repository<ActorTemplate, String> actorTemplateRepository;
  private final Repository<MapData, String> mapRepository;
  private final TilePalette tilePalette;
  private final ActorFactory actorFactory;
  private final WorldAtlas worldAtlas;

  public MapLoader(
      Repository<ActorTemplate, String> actorTemplateRepository,
      Repository<MapData, String> mapRepository,
      TilePalette tilePalette,
      ActorFactory actorFactory,
      WorldAtlas worldAtlas
  ) {
    this.actorTemplateRepository = actorTemplateRepository;
    this.mapRepository = mapRepository;
    this.tilePalette = tilePalette;
    this.actorFactory = actorFactory;
    this.worldAtlas = worldAtlas;
  }

  public void loadMaps(GameState gameState) {
    mapRepository.findAll().forEach(mapData -> loadMap(gameState, mapData));
  }

  public Optional<TileMap> loadMap(GameState gameState, String mapId) {
    return mapRepository.findById(mapId).map(mapData -> loadMap(gameState, mapData));
  }

  public TileMap loadMap(GameState gameState, MapData mapData) {
    TileMap tileMap = mapData.toTileMap(tilePalette);
    worldAtlas.register(tileMap);
    reconcileAtlasNeighbors(tileMap);
    gameState.addMap(tileMap);

    loadActorsOnMap(gameState, mapData);
    return tileMap;
  }

    private void reconcileAtlasNeighbors(TileMap tileMap) {
    tileMap.getWorldCoordinate().ifPresent(coordinate -> {
      for (CardinalDirection direction : CardinalDirection.values()) {
        if (tileMap.neighbor(direction).isEmpty()) {
          worldAtlas.findMapIdAt(coordinate.step(direction))
              .ifPresent(neighborId -> tileMap.connectNeighbor(direction, neighborId));
        }
      }
    });
  }

  private void loadActorsOnMap(GameState gameState, MapData mapData) {
    for (ActorSpawn actorSpawn : mapData.getSpawns()) {
      Optional<ActorTemplate> actorTemplate = actorTemplateRepository.findById(actorSpawn.templateId());
      if (actorTemplate.isEmpty()) {
        throw new IllegalStateException("Unknown actor template '" + actorSpawn.templateId() + "' in map " + mapData.getId());
      }
      gameState.addActor(actorFactory.createFromTemplate(actorTemplate.get(), actorSpawn, mapData.getId()));
    }
  }

  public void unloadMap(GameState gameState, String mapId) {
    gameState.actorsOnMap(mapId).forEach(actor -> gameState.removeActor(actor.getId()));

    gameState.removeMap(mapId);

    gameState.projectiles().stream()
        .filter(projectile -> projectile.isOnMap(mapId))
        .forEach(projectile -> gameState.removeProjectile(projectile.id));
  }

}
