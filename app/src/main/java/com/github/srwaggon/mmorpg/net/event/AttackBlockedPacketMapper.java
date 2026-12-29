package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.WorldEvent.AttackBlocked;

import static com.github.srwaggon.mmorpg.net.Packet.BlockEvent;
import static com.github.srwaggon.mmorpg.net.Packet.GameEvent;

public class AttackBlockedPacketMapper implements TypeHandler<AttackBlocked, GameEvent> {
  @Override
  public Class<AttackBlocked> handledType() {
    return AttackBlocked.class;
  }

  @Override
  public GameEvent handle(AttackBlocked event) {
    return new BlockEvent(
        event.mapId(),
        event.defenderId(),
        event.x(),
        event.y()
    );
  }
}
