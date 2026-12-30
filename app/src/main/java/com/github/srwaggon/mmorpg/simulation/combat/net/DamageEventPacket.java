package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

public record DamageEventPacket(
    String mapId,
    String targetId,
    int amount,
    float x,
    float y
) implements GameEventPacket {}
