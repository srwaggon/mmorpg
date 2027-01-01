package com.github.srwaggon.mmorpg.net.session;

import com.github.srwaggon.mmorpg.ability.net.AbilitySummaryPacket;
import com.github.srwaggon.mmorpg.actor.net.ActorRecordSummaryPacket;
import com.github.srwaggon.mmorpg.crafting.net.RecipeSummaryPacket;
import com.github.srwaggon.mmorpg.item.net.ItemSummaryPacket;
import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.prop.PropDefinition;

import java.util.List;

public record WelcomePacket(
    String id,
    List<ActorRecordSummaryPacket> actorTemplates,
    List<PropDefinition> propDefinitions,
    List<RecipeSummaryPacket> recipes,
    List<ItemSummaryPacket> itemCatalog,
    List<AbilitySummaryPacket> abilities
) implements Packet {}
