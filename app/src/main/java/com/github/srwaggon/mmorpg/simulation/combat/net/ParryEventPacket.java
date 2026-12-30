package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

public record ParryEventPacket(
    String mapId,
    String defenderId,
    float x,
    float y
) implements GameEventPacket {}
