package com.github.srwaggon.mmorpg.simulation.movement.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record MoveInputPacket(float dx, float dy) implements Packet {}
