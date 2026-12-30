package com.github.srwaggon.mmorpg.world.map.tile.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

import jakarta.annotation.Nullable;

public record SetTilePropertyInputPacket(
    int tileX,
    int tileY,
    @Nullable String spriteId,
    @Nullable String foregroundSpriteId,
    @Nullable Boolean blocksWalking,
    @Nullable Boolean blocksFlying
) implements Packet {}
