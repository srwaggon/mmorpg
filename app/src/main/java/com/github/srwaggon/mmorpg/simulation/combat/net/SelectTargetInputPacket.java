package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record SelectTargetInputPacket(String targetActorId) implements Packet {}
