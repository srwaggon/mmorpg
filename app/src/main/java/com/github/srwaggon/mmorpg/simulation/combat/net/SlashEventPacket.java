package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

public record SlashEventPacket(
    String attackerId,
    String mapId,
    float x,
    float y,
    float angle,
    float radius
) implements GameEventPacket {}
