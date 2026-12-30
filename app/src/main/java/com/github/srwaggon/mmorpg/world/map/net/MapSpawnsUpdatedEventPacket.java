package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

import java.util.List;

public record MapSpawnsUpdatedEventPacket(
    String mapId,
    List<ActorSpawn> spawns
) implements GameEventPacket {}
