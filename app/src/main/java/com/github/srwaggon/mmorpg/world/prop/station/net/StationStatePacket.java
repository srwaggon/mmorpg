package com.github.srwaggon.mmorpg.world.prop.station.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

import jakarta.annotation.Nullable;

public record StationStatePacket(
    @Nullable String propId,
    @Nullable String stationType,
    int tier,
    @Nullable String displayName
) implements Packet {}
