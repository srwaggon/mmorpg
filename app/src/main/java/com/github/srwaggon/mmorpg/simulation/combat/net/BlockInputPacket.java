package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record BlockInputPacket(boolean isBlocking) implements Packet {}
