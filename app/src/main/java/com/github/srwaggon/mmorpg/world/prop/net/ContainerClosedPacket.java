package com.github.srwaggon.mmorpg.world.prop.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record ContainerClosedPacket(
    String propId
) implements Packet {}
