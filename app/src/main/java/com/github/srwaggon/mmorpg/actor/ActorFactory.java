package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.actor.controller.ActorAiController;
import com.github.srwaggon.mmorpg.item.loot.LootTable;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.TargetingPolicy;
import com.github.srwaggon.mmorpg.world.map.TileMap;

public class ActorFactory {

  private final TargetingPolicy targetingPolicy;
  private final MeleeResolver meleeResolver;

  public ActorFactory(
      TargetingPolicy targetingPolicy,
      MeleeResolver meleeResolver
  ) {
    this.meleeResolver = meleeResolver;
    this.targetingPolicy = targetingPolicy;
  }

  public Actor createFromTemplate(ActorTemplate template, ActorSpawn actorSpawn, String mapId) {
    float spawnPixelX = actorSpawn.tileX() * TileMap.TILE_SIZE + (TileMap.TILE_SIZE - template.getWidth()) / 2f;
    float spawnPixelY = actorSpawn.tileY() * TileMap.TILE_SIZE + (TileMap.TILE_SIZE - template.getHeight()) / 2f;
    String resolvedName = resolveActorName(template, actorSpawn);


    var aiController = new ActorAiController(
        targetingPolicy,
        meleeResolver
    );

    return new Actor()
        .withId(actorSpawn.spawnId())
        .withName(resolvedName)
        .withFactions(template.getFactions())
        .withController(aiController)

        .withSpawnMapId(mapId)
        .withSpawnX(spawnPixelX)
        .withSpawnY(spawnPixelY)
        .withRespawnDelayMs(template.getRespawnDelayMs())

        .withMapId(mapId)
        .withX(spawnPixelX)
        .withY(spawnPixelY)

        .withHeight(template.getHeight())
        .withWidth(template.getWidth())

        .withMoveSpeed(template.getMoveSpeed() > 0f ? template.getMoveSpeed() : Actor.DEFAULT_MOVE_SPEED)
        .withMovementStyle(template.getMovementStyle())

        .withAttackCooldownMs(template.getAttackCooldownMs())
        .withAttackDamageMelee(template.getAttackDamageMelee())
        .withAttackRangeMelee(template.getAttackRangeMelee())

        .withHitPointsMaximum(template.getHitPointsMaximum())
        .withHitPoints(template.getHitPointsMaximum())
        .withBaseDeflections(template.getBaseDeflections())
        .withBaseResistances(template.getBaseResistances())
        .withBaseReductions(template.getBaseReductions())

        .withLootTable(new LootTable(template.getLootTable()))

        .withRenderHeight(getEffectiveRenderHeight(template))
        .withRenderWidth(getEffectiveRenderWidth(template))
        .withSpriteId(template.getSpriteId())
        .withSpriteAnchor(template.getSpriteAnchor())
        .withColor(template.getColor())
        ;
  }

  private static String resolveActorName(ActorTemplate template, ActorSpawn actorSpawn) {
    String override = actorSpawn.nameOverride();
    return (override != null && !override.isBlank()) ? override.trim() : template.getName();
  }


  private static float getEffectiveRenderWidth(ActorTemplate template) {
    return template.getRenderWidth() > 0f
        ? template.getRenderWidth()
        : template.getWidth();
  }

  private static float getEffectiveRenderHeight(ActorTemplate template) {
    return template.getRenderHeight() > 0f
        ? template.getRenderHeight()
        : template.getHeight();
  }
}
