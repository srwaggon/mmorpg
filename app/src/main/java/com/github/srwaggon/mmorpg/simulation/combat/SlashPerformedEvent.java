package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.world.GameEvent;

public record SlashPerformedEvent(
    String attackerId,
    String mapId,
    float x,
    float y,
    float angle,
    float radius
) implements GameEvent {}
