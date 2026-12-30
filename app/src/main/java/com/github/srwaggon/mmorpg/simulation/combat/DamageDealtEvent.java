package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.world.GameEvent;

public record DamageDealtEvent(
    String mapId,
    String targetId,
    int amount,
    float x,
    float y
) implements GameEvent {}
