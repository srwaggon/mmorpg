package com.github.srwaggon.mmorpg.world.prop.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.world.prop.PropDefinition;

public record SavePropDefinitionInputPacket(
    PropDefinition definition
) implements Packet {}
