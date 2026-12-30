package com.github.srwaggon.mmorpg.item.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record UseItemInputPacket(int inventorySlotIndex) implements Packet {}
