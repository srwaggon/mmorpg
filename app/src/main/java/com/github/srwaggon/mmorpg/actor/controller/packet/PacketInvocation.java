package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.world.GameState;

public record PacketInvocation<P extends Packet>(
    GameState gameState,
    Actor actor,
    P packet,
    long nowMs
) {}
