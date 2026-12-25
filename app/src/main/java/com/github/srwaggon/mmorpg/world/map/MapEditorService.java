package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.actor.ActorFactory;
import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.actor.ActorTemplate;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.utilities.Identities;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.WarpTarget;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

import static com.github.srwaggon.mmorpg.net.Packet.TileUpdatedEvent;

public class MapEditorService {
  private final MapService mapService;
  private Repository<ActorTemplate, String> actorTemplateRepository;
  private ActorFactory actorFactory;

  public MapEditorService(
      MapService mapService,
      Repository<ActorTemplate, String> actorTemplateRepository, ActorFactory actorFactory
  ) {
    this.mapService = mapService;
    this.actorTemplateRepository = actorTemplateRepository;
    this.actorFactory = actorFactory;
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
      @Nullable String templateId,
      @Nullable String nameOverride
  ) {
    if (tileMap.outOfBounds(tileX, tileY)) {
      return false;
    }

    boolean clearing = templateId == null || templateId.isBlank();
    if (clearing) {
      List<ActorSpawn> removed = tileMap.removeSpawnsAt(tileX, tileY);
      removed.forEach(spawn -> gameState.removeActor(spawn.spawnId()));
      mapService.save(tileMap);
      gameState.emit(new Packet.MapSpawnsUpdatedEvent(tileMap.id, tileMap.spawns()));
      return true;
    }

    Optional<ActorTemplate> templateOptional = actorTemplateRepository.findById(templateId.trim());
    if (templateOptional.isEmpty()) {
      return false;
    }

    String normalizedName = (nameOverride == null || nameOverride.isBlank()) ? null : nameOverride.trim();
    String spawnId = Identities.newUnique("spawn-" + templateId.trim() + "-", "");
    ActorSpawn newSpawn = new ActorSpawn(spawnId, templateId.trim(), tileX, tileY, normalizedName);

    List<ActorSpawn> replaced = tileMap.replaceSpawnAt(newSpawn);
    replaced.forEach(oldSpawn -> gameState.removeActor(oldSpawn.spawnId()));

    Actor liveActor = actorFactory.createFromTemplate(templateOptional.get(), newSpawn, tileMap.id);
    gameState.addActor(liveActor);

    mapService.save(tileMap);
    gameState.emit(new Packet.MapSpawnsUpdatedEvent(tileMap.id, tileMap.spawns()));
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


}
