package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.world.GameEvent;

import java.util.List;

public record MapSpawnsUpdatedEvent(
    String mapId,
    List<ActorSpawn> spawns
) implements GameEvent {}
