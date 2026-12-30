package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

public record RemoteTargetActionEventPacket(
    String actorId,
    String mapId,
    String targetId,
    float targetX,
    float targetY,
    String spriteId,
    int damage
) implements GameEventPacket {}
