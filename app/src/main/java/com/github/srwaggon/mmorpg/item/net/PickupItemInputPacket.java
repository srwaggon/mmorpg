package com.github.srwaggon.mmorpg.item.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record PickupItemInputPacket(String groundItemId) implements Packet {}
