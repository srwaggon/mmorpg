package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;

import java.util.List;

public record MapDataPacket(
    String mapId,
    int tileSize,
    WorldCoordinate worldCoordinate,
    Tile[][] tiles,
    List<ActorSpawn> spawns
) implements Packet {}
