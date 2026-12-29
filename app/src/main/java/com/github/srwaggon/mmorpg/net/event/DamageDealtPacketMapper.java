package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.utility.TypeHandler;

import static com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import static com.github.srwaggon.mmorpg.world.WorldEvent.DamageDealt;

public class DamageDealtPacketMapper implements TypeHandler<DamageDealt, GameEvent> {
  @Override
  public Class<DamageDealt> handledType() {
    return DamageDealt.class;
  }

  @Override
  public GameEvent handle(DamageDealt event) {
    return new Packet.DamageEvent(
        event.mapId(),
        event.targetId(),
        event.amount(),
        event.x(),
        event.y()
    );
  }
}
