package com.github.srwaggon.mmorpg.net.session;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record JoinErrorPacket(String reason) implements Packet {}
