package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.actor.controller.ActorAiController;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.TargetingPolicy;
import com.github.srwaggon.mmorpg.world.map.TileMap;

public class ActorFactory {

  private final TargetingPolicy targetingPolicy;
  private final MeleeResolver meleeResolver;
  private final ActorSerializer actorSerializer;

  public ActorFactory(
      TargetingPolicy targetingPolicy,
      MeleeResolver meleeResolver,
      ActorSerializer actorSerializer
  ) {
    this.meleeResolver = meleeResolver;
    this.targetingPolicy = targetingPolicy;
    this.actorSerializer = actorSerializer;
  }

  public Actor createFromRecord(ActorRecord record, ActorSpawn actorSpawn, String mapId) {
    float spawnPixelX = actorSpawn.tileX() * TileMap.TILE_SIZE + (TileMap.TILE_SIZE - record.width()) / 2f;
    float spawnPixelY = actorSpawn.tileY() * TileMap.TILE_SIZE + (TileMap.TILE_SIZE - record.height()) / 2f;

    String resolvedName = resolveActorName(record, actorSpawn);

    ActorAiController aiController = new ActorAiController(targetingPolicy, meleeResolver);

    return actorSerializer.hydrate(record)
        .withId(actorSpawn.spawnId())
        .withName(resolvedName)
        .withController(aiController)

        .withSpawnMapId(mapId)
        .withSpawnX(spawnPixelX)
        .withSpawnY(spawnPixelY)

        .withMapId(mapId)
        .withX(spawnPixelX)
        .withY(spawnPixelY)

        .withConsumesAmmunition(Boolean.TRUE.equals(record.consumesAmmunition()))
        ;
  }

  private static String resolveActorName(ActorRecord record, ActorSpawn actorSpawn) {
    String override = actorSpawn.nameOverride();
    return (override != null && !override.isBlank()) ? override.trim() : record.name();
  }


}
