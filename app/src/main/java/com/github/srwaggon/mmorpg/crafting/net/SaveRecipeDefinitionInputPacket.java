package com.github.srwaggon.mmorpg.crafting.net;

import com.github.srwaggon.mmorpg.crafting.RecipeDefinition;
import com.github.srwaggon.mmorpg.net.packet.Packet;

public record SaveRecipeDefinitionInputPacket(
    RecipeDefinition recipe
) implements Packet {}
