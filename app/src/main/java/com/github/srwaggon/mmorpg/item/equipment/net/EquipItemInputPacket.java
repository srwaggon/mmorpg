package com.github.srwaggon.mmorpg.item.equipment.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record EquipItemInputPacket(int inventorySlotIndex) implements Packet {}
