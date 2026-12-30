package com.github.srwaggon.mmorpg.world.map.tile.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

import jakarta.annotation.Nullable;

public record SetTileSpawnInputPacket(
    int tileX,
    int tileY,
    @Nullable String templateId,
    @Nullable String nameOverride
) implements Packet {}
