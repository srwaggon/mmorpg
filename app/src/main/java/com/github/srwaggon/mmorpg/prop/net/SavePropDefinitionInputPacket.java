package com.github.srwaggon.mmorpg.prop.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.prop.PropDefinition;

public record SavePropDefinitionInputPacket(
    PropDefinition definition
) implements Packet {}
