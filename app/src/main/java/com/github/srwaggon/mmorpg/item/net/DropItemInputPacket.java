package com.github.srwaggon.mmorpg.item.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record DropItemInputPacket(int inventorySlotIndex, int quantity) implements Packet {}
