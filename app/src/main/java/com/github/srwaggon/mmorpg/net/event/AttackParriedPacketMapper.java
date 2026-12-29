package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.utility.TypeHandler;

import static com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import static com.github.srwaggon.mmorpg.world.WorldEvent.AttackParried;

public class AttackParriedPacketMapper implements TypeHandler<AttackParried, GameEvent> {
  @Override
  public Class<AttackParried> handledType() {
    return AttackParried.class;
  }

  @Override
  public GameEvent handle(AttackParried event) {
    return new Packet.ParryEvent(
        event.mapId(),
        event.defenderId(),
        event.x(),
        event.y()
    );
  }
}
