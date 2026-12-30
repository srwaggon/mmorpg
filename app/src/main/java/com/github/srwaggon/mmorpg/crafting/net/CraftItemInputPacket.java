package com.github.srwaggon.mmorpg.crafting.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

import jakarta.annotation.Nullable;

public record CraftItemInputPacket(
    String recipeId,
    @Nullable String stationPropId
) implements Packet {}
