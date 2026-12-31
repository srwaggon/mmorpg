package com.github.srwaggon.mmorpg.world.prop.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record DeletePropDefinitionInputPacket(
    String definitionId
) implements Packet {}
