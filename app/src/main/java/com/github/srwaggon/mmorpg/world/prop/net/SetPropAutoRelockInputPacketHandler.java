package com.github.srwaggon.mmorpg.world.prop.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionService;

public class SetPropAutoRelockInputPacketHandler implements PacketHandler<SetPropAutoRelockInputPacket> {
  private PropSessionService propSessionService;

  public SetPropAutoRelockInputPacketHandler(
      PropSessionService propSessionService
  ) {
    this.propSessionService = propSessionService;
  }

  @Override
  public void handle(PacketInvocation<SetPropAutoRelockInputPacket> invocation) {
    Actor actor = invocation.actor();
    String propId = invocation.packet().propId();
    if (actor == null || actor.mapId == null || propId == null) {
      return;
    }
    invocation.gameState().getMap(actor.mapId)
        .flatMap(tileMap -> tileMap.findPropById(propId))
        .ifPresent(prop -> {
          if (prop.canOwnerConfigureAutoRelock(actor.id)) {
            prop.setAutoRelockEnabled(invocation.packet().enabled());
            propSessionService.broadcastContainerSnapshotToViewers(invocation.gameState(), prop);
          }
        });
  }
}
