package com.github.srwaggon.mmorpg.world.prop.interaction.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

import jakarta.annotation.Nullable;

public record InteractInputPacket(@Nullable String targetPropId) implements Packet {}
