package com.github.srwaggon.mmorpg.world.prop.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

import jakarta.annotation.Nullable;

public record PlacePropInputPacket(
    String definitionId,
    float x,
    float y,
    @Nullable String customText
) implements Packet {}
