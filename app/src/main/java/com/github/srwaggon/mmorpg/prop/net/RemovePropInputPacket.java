package com.github.srwaggon.mmorpg.prop.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record RemovePropInputPacket(
    String propId
) implements Packet {}
