package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.actor.ActorFactory;
import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.actor.ActorRecord;
import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.WorldAtlas;
import com.github.srwaggon.mmorpg.world.map.tile.TilePalette;
import com.github.srwaggon.mmorpg.world.prop.PropRegistry;
import com.github.srwaggon.mmorpg.world.prop.lifecycle.PropContainerInitializer;

import java.util.Optional;

public class MapLoader {

  private final Repository<ActorRecord, String> actorRepository;
  private final Repository<TileMapRecord, String> tileMapRepository;
  private final TilePalette tilePalette;
  private final ActorFactory actorFactory;
  private final WorldAtlas worldAtlas;
  private final PropRegistry propRegistry;
  private final PropContainerInitializer containerInitializer;

  public MapLoader(
      Repository<ActorRecord, String> actorRepository,
      Repository<TileMapRecord, String> tileMapRepository,
      TilePalette tilePalette,
      ActorFactory actorFactory,
      WorldAtlas worldAtlas,
      PropRegistry propRegistry,
      PropContainerInitializer containerInitializer
  ) {
    this.actorRepository = actorRepository;
    this.tileMapRepository = tileMapRepository;
    this.tilePalette = tilePalette;
    this.actorFactory = actorFactory;
    this.worldAtlas = worldAtlas;
    this.propRegistry = propRegistry;
    this.containerInitializer = containerInitializer;
  }

  public void loadMaps(GameState gameState) {
    tileMapRepository.findAll().forEach(mapData -> loadMap(gameState, mapData));
  }

  public Optional<TileMap> loadMap(GameState gameState, String mapId) {
    return tileMapRepository.findById(mapId).map(mapData -> loadMap(gameState, mapData));
  }

  public TileMap loadMap(GameState gameState, TileMapRecord tileMapRecord) {
    TileMap tileMap = tileMapRecord.toTileMap(tilePalette, propRegistry, containerInitializer);
    worldAtlas.register(tileMap);
    reconcileAtlasNeighbors(tileMap);
    gameState.addMap(tileMap);

    loadActorsOnMap(gameState, tileMapRecord);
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

  private void loadActorsOnMap(GameState gameState, TileMapRecord tileMapRecord) {
    for (ActorSpawn actorSpawn : tileMapRecord.spawns()) {
      Optional<ActorRecord> actorRecord = actorRepository.findById(actorSpawn.templateId());
      if (actorRecord.isEmpty()) {
        String errorMessage = "Unknown actor template '" + actorSpawn.templateId() + "' in map " + tileMapRecord.id();
//        throw new IllegalStateException(errorMessage);
        System.err.println(errorMessage);
        continue;
      }
      gameState.addActor(actorFactory.createFromRecord(actorRecord.get(), actorSpawn, tileMapRecord.id()));
    }
  }

}
