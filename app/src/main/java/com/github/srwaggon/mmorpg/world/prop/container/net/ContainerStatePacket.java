package com.github.srwaggon.mmorpg.world.prop.container.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.item.inventory.net.InventorySlotStatePacket;

import java.util.List;

public record ContainerStatePacket(
    String propId,
    String displayName,
    boolean allowDeposits,
    int capacity, List<InventorySlotStatePacket> slots,
    boolean canConfigureAutoRelock,
    boolean autoRelockEnabled
) implements Packet {}
