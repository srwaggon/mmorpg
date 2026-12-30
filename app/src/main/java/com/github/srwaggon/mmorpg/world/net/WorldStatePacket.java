package com.github.srwaggon.mmorpg.world.net;

import com.github.srwaggon.mmorpg.item.ground.net.GroundItemStatePacket;
import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;
import com.github.srwaggon.mmorpg.actor.net.ActorStatePacket;
import com.github.srwaggon.mmorpg.simulation.combat.net.ProjectileStatePacket;
import com.github.srwaggon.mmorpg.world.prop.net.PropStatePacket;

import java.util.List;

public record WorldStatePacket(
    String mapId,
    List<ActorStatePacket> actors,
    List<ProjectileStatePacket> projectiles,
    List<GroundItemStatePacket> groundItems,
    List<PropStatePacket> props,
    List<GameEventPacket> events
) implements Packet {}
