package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

import jakarta.annotation.Nullable;

public record MoveInventoryItemInputPacket(int fromSlotIndex, int toSlotIndex,
                                           @Nullable Integer quantity) implements Packet {}
