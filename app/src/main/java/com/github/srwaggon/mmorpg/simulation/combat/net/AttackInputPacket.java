package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.world.CardinalDirection;

public record AttackInputPacket(CardinalDirection direction) implements Packet {}
