package com.github.srwaggon.mmorpg.crafting.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

import java.util.List;

public record RecipesUpdatedPacket(
    List<RecipeSummaryPacket> recipes
) implements Packet {}
