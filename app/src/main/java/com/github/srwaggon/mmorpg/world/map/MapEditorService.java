package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.actor.ActorFactory;
import com.github.srwaggon.mmorpg.actor.ActorRecord;
import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.simulation.combat.MapSpawnsUpdatedEvent;
import com.github.srwaggon.mmorpg.world.map.tile.TileUpdatedEvent;
import com.github.srwaggon.mmorpg.world.WarpTarget;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.PropDefinition;
import com.github.srwaggon.mmorpg.world.prop.PropRegistry;
import com.github.srwaggon.mmorpg.world.prop.container.PropContainerInitializer;
import com.github.srwaggon.mmorpg.world.prop.persistence.PropContainerPersistenceService;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class MapEditorService {
  private final MapService mapService;
  private final Repository<ActorRecord, String> actorRepository;
  private final ActorFactory actorFactory;
  private final PropRegistry propRegistry;
  private final PropContainerInitializer propContainerInitializer;
  private final PropContainerPersistenceService propContainerPersistenceService;

  public MapEditorService(
      MapService mapService,
      Repository<ActorRecord, String> actorRepository,
      ActorFactory actorFactory,
      PropRegistry propRegistry,
      PropContainerInitializer propContainerInitializer,
      PropContainerPersistenceService propContainerPersistenceService
  ) {
    this.mapService = mapService;
    this.actorRepository = actorRepository;
    this.actorFactory = actorFactory;
    this.propRegistry = propRegistry;
    this.propContainerInitializer = propContainerInitializer;
    this.propContainerPersistenceService = propContainerPersistenceService;
  }

  public Optional<Tile> setTileProperties(
      GameState gameState,
      String mapId,
      int tileX,
      int tileY,
      String spriteId,
      String foregroundSpriteId, Boolean blocksWalking,
      Boolean blocksFlying
  ) {
    Optional<TileMap> mapOptional = gameState.getMap(mapId);
    if (mapOptional.isEmpty()) {
      return Optional.empty();
    }

    TileMap tileMap = mapOptional.get();
    if (tileMap.outOfBounds(tileX, tileY)) {
      return Optional.empty();
    }

    Tile updatedTile = applyTileUpdates(tileX, tileY, spriteId, foregroundSpriteId, blocksWalking, blocksFlying, tileMap);

    tileMap.setTile(tileX, tileY, updatedTile);
    mapService.save(tileMap);

    gameState.emit(new TileUpdatedEvent(mapId, tileX, tileY, updatedTile));
    return Optional.of(updatedTile);
  }

  public boolean setTileSpawn(
      GameState gameState,
      TileMap tileMap,
      int tileX,
      int tileY,
      @Nullable String actorId,
      @Nullable String nameOverride
  ) {
    if (tileMap.outOfBounds(tileX, tileY)) {
      return false;
    }

    boolean clearing = actorId == null || actorId.isBlank();
    if (clearing) {
      List<ActorSpawn> removed = tileMap.removeSpawnsAt(tileX, tileY);
      removed.forEach(spawn -> gameState.removeActor(spawn.spawnId()));
      mapService.save(tileMap);
      gameState.emit(new MapSpawnsUpdatedEvent(tileMap.id, tileMap.spawns()));
      return true;
    }

    Optional<ActorRecord> actorRecordOptional = actorRepository.findById(actorId.trim());
    if (actorRecordOptional.isEmpty()) {
      return false;
    }

    String normalizedName = (nameOverride == null || nameOverride.isBlank()) ? null : nameOverride.trim();
    String spawnId = Identities.newUnique("spawn-" + actorId.trim() + "-", "");
    ActorSpawn newSpawn = new ActorSpawn(spawnId, actorId.trim(), tileX, tileY, normalizedName);

    List<ActorSpawn> replaced = tileMap.replaceSpawnAt(newSpawn);
    replaced.forEach(oldSpawn -> gameState.removeActor(oldSpawn.spawnId()));

    Actor liveActor = actorFactory.createFromRecord(actorRecordOptional.get(), newSpawn, tileMap.id);
    gameState.addActor(liveActor);

    mapService.save(tileMap);
    gameState.emit(new MapSpawnsUpdatedEvent(tileMap.id, tileMap.spawns()));
    return true;
  }


  private Tile applyTileUpdates(
      int tileX,
      int tileY,
      String spriteId,
      String foregroundSpriteId,
      Boolean blocksWalking,
      Boolean blocksFlying,
      TileMap tileMap
  ) {
    Tile updatedTile = tileMap.tileAt(tileX, tileY);
    if (spriteId != null) {
      updatedTile = updatedTile.withSpriteId(normalizeSpriteId(spriteId));
    }
    if (foregroundSpriteId != null) {
      updatedTile = updatedTile.withForegroundSpriteId(normalizeSpriteId(foregroundSpriteId));
    }
    if (blocksWalking != null) {
      updatedTile = updatedTile.withBlocksWalking(blocksWalking);
    }
    if (blocksFlying != null) {
      updatedTile = updatedTile.withBlocksFlying(blocksFlying);
    }
    return updatedTile;
  }

  private String normalizeSpriteId(String rawSpriteId) {
    return rawSpriteId.isBlank() ? null : rawSpriteId.trim();
  }

  public Optional<Tile> setTileWarp(
      GameState gameState,
      TileMap tileMap,
      int tileX,
      int tileY,
      @Nullable String targetMapId,
      @Nullable WorldCoordinate worldCoordinate,
      int targetTileX,
      int targetTileY
  ) {
    if (tileMap.outOfBounds(tileX, tileY)) {
      return Optional.empty();
    }

    String normalizedMapId = (targetMapId == null || targetMapId.isBlank()) ? null : targetMapId.trim();
    WorldCoordinate normalizedCoordinate = (worldCoordinate == null || worldCoordinate.worldId() == null || worldCoordinate.worldId().isBlank())
        ? null
        : new WorldCoordinate(worldCoordinate.worldId().trim(), worldCoordinate.x(), worldCoordinate.y());

    WarpTarget candidate = new WarpTarget(normalizedMapId, normalizedCoordinate, targetTileX, targetTileY);
    Tile updatedTile = tileMap.tileAt(tileX, tileY).withWarpTarget(candidate.isEmpty() ? null : candidate);

    tileMap.setTile(tileX, tileY, updatedTile);
    mapService.save(tileMap);

    gameState.emit(new TileUpdatedEvent(tileMap.id, tileX, tileY, updatedTile));
    return Optional.of(updatedTile);
  }

  public Optional<Prop> placeProp(
      TileMap tileMap,
      String definitionId,
      float x,
      float y,
      @Nullable String customText
  ) {
    if (definitionId == null || definitionId.isBlank()) {
      return Optional.empty();
    }

    Optional<PropDefinition> definitionOptional = propRegistry.findById(definitionId.trim());
    if (definitionOptional.isEmpty()) {
      return Optional.empty();
    }

    String normalizedText = (customText == null || customText.isBlank()) ? null : customText.trim();
    String propId = Identities.newUnique("prop-" + definitionId.trim() + "-", "");
    Prop prop = new Prop(propId, tileMap.id, definitionOptional.get(), x, y, normalizedText);
    propContainerInitializer.populateInitialItems(prop);

    tileMap.addProp(prop);
    mapService.save(tileMap);
    return Optional.of(prop);
  }

  public boolean removeProp(TileMap tileMap, String propId) {
    if (propId == null || propId.isBlank()) {
      return false;
    }

    boolean removed = tileMap.removePropById(propId.trim());
    if (removed) {
      mapService.save(tileMap);
      propContainerPersistenceService.deleteSavedState(propId.trim());
    }
    return removed;
  }
}
