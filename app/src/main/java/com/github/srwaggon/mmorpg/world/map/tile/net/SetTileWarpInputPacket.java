package com.github.srwaggon.mmorpg.world.map.tile.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;

import jakarta.annotation.Nullable;

public record SetTileWarpInputPacket(
    int tileX,
    int tileY,
    String targetMapId,
    @Nullable WorldCoordinate worldCoordinate,
    int targetTileX,
    int targetTileY
) implements Packet {}
