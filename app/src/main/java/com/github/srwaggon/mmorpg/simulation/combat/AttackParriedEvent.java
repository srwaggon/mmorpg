package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.world.GameEvent;

public record AttackParriedEvent(
    String mapId,
    String defenderId,
    float x,
    float y
) implements GameEvent {}
