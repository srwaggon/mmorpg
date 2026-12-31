package com.github.srwaggon.mmorpg.prop.container.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record ContainerClosedPacket(
    String propId
) implements Packet {}
