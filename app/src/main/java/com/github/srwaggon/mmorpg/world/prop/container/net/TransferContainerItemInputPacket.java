package com.github.srwaggon.mmorpg.world.prop.container.net;

import com.github.srwaggon.mmorpg.item.inventory.TransferDirection;
import com.github.srwaggon.mmorpg.net.packet.Packet;

import jakarta.annotation.Nullable;

public record TransferContainerItemInputPacket(
    String propId,
    TransferDirection direction,
    int fromSlotIndex,
    @Nullable Integer toSlotIndex,
    @Nullable Integer quantity
) implements Packet {}
