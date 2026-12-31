package com.github.srwaggon.mmorpg.prop.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.prop.PropDefinition;

import java.util.List;

public record PropDefinitionsUpdatedPacket(
    List<PropDefinition> propDefinitions
) implements Packet {}
