package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

import com.github.srwaggon.mmorpg.simulation.combat.DamageDealtEvent;

public class DamageDealtTranslator implements TypeHandler<DamageDealtEvent, GameEventPacket> {
  @Override
  public Class<DamageDealtEvent> handledType() {
    return DamageDealtEvent.class;
  }

  @Override
  public GameEventPacket handle(DamageDealtEvent event) {
    return new DamageEventPacket(
        event.mapId(),
        event.targetId(),
        event.amount(),
        event.x(),
        event.y()
    );
  }
}
