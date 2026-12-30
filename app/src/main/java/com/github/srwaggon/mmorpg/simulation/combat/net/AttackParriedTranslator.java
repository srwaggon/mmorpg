package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

import com.github.srwaggon.mmorpg.simulation.combat.AttackParriedEvent;

public class AttackParriedTranslator implements TypeHandler<AttackParriedEvent, GameEventPacket> {
  @Override
  public Class<AttackParriedEvent> handledType() {
    return AttackParriedEvent.class;
  }

  @Override
  public GameEventPacket handle(AttackParriedEvent event) {
    return new ParryEventPacket(
        event.mapId(),
        event.defenderId(),
        event.x(),
        event.y()
    );
  }
}
