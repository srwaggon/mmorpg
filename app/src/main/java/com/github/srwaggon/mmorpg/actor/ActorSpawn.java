package com.github.srwaggon.mmorpg.actor;

public record ActorSpawn(
    String spawnId,
    String templateId,
    int tileX,
    int tileY
) {
}
