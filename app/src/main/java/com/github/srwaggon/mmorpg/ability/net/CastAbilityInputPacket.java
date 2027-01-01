package com.github.srwaggon.mmorpg.ability.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import org.jspecify.annotations.Nullable;

public record CastAbilityInputPacket(
    String abilityId,
    @Nullable CardinalDirection direction,
    @Nullable Float targetX,
    @Nullable Float targetY
) implements Packet {}
