package com.github.srwaggon.mmorpg.item.inventory.net;

import com.github.srwaggon.mmorpg.item.ground.GroundItemPickupService;
import com.github.srwaggon.mmorpg.item.net.PickupItemInputPacket;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;

public class PickupItemInputPacketHandler implements PacketHandler<PickupItemInputPacket> {
  private final GroundItemPickupService pickupService;

  public PickupItemInputPacketHandler(GroundItemPickupService pickupService) {
    this.pickupService = pickupService;
  }

  @Override
  public void handle(PacketInvocation<PickupItemInputPacket> invocation) {
    pickupService.tryPickup(invocation.gameState(), invocation.actor(), invocation.packet().groundItemId());
  }
}
