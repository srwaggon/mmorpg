package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.utility.TypeHandler;

import static com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import static com.github.srwaggon.mmorpg.net.Packet.SlashEvent;
import static com.github.srwaggon.mmorpg.world.WorldEvent.SlashPerformed;

public class SlashPerformedTranslator implements TypeHandler<SlashPerformed, GameEvent> {
  @Override
  public Class<SlashPerformed> handledType() {
    return SlashPerformed.class;
  }

  @Override
  public SlashEvent handle(SlashPerformed event) {
    return new SlashEvent(
        event.attackerId(),
        event.mapId(),
        event.x(),
        event.y(),
        event.angle(),
        event.radius()
    );
  }
}
