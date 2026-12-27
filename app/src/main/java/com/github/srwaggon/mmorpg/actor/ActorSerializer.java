package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.item.loot.LootTable;

public class ActorSerializer {

  public Actor hydrate(ActorRecord record) {
    return new Actor()
        .withId(record.id())
        .withName(record.name())
        .withFactions(record.factions())

        .withRespawnDelayMs(record.respawnDelayMs())

        .withHeight(record.height())
        .withWidth(record.width())

        .withMoveSpeed(record.moveSpeed() > 0f ? record.moveSpeed() : Actor.DEFAULT_MOVE_SPEED)
        .withMovementStyle(record.movementStyle())

        .withAttackCooldownMs(record.attackCooldownMs())
        .withAttackDamageMelee(record.attackDamageMelee())
        .withAttackRangeMelee(record.attackRangeMelee())

        .withHitPointsMaximum(record.hitPointsMaximum())
        .withHitPoints(record.hitPointsMaximum())
        .withBaseDeflections(record.baseDeflections())
        .withBaseResistances(record.baseResistances())
        .withBaseReductions(record.baseReductions())

        .withLootTable(new LootTable(record.lootTable()))

        .withRenderHeight(getEffectiveRenderHeight(record))
        .withRenderWidth(getEffectiveRenderWidth(record))
        .withSpriteId(record.spriteId())
        .withSpriteAnchor(record.spriteAnchor())
        .withColor(record.color());
  }

  private float getEffectiveRenderWidth(ActorRecord record) {
    return record.renderWidth() > 0f
        ? record.renderWidth()
        : record.width();
  }

  private float getEffectiveRenderHeight(ActorRecord record) {
    return record.renderHeight() > 0f
        ? record.renderHeight()
        : record.height();
  }
}
