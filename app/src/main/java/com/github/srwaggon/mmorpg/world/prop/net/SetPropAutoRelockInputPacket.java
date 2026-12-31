package com.github.srwaggon.mmorpg.world.prop.net;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.github.srwaggon.mmorpg.net.packet.Packet;

@JsonTypeName("SET_PROP_AUTO_RELOCK")
public record SetPropAutoRelockInputPacket(
    String propId,
    boolean enabled
) implements Packet {}
