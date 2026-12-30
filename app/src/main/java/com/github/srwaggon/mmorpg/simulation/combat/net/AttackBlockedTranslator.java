package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.simulation.combat.AttackBlockedEvent;
import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

public class AttackBlockedTranslator implements TypeHandler<AttackBlockedEvent, GameEventPacket> {
  @Override
  public Class<AttackBlockedEvent> handledType() {
    return AttackBlockedEvent.class;
  }

  @Override
  public GameEventPacket handle(AttackBlockedEvent event) {
    return new BlockEventPacket(
        event.mapId(),
        event.defenderId(),
        event.x(),
        event.y()
    );
  }
}
