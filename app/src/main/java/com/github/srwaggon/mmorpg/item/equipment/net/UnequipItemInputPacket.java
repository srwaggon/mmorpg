package com.github.srwaggon.mmorpg.item.equipment.net;

import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.net.packet.Packet;

public record UnequipItemInputPacket(EquipmentSlot slot) implements Packet {}
