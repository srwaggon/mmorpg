package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.simulation.combat.SlashPerformedEvent;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;

public class SlashPerformedTranslator implements TypeHandler<SlashPerformedEvent, GameEventPacket> {
  @Override
  public Class<SlashPerformedEvent> handledType() {
    return SlashPerformedEvent.class;
  }

  @Override
  public SlashEventPacket handle(SlashPerformedEvent event) {
    return new SlashEventPacket(
        event.attackerId(),
        event.mapId(),
        event.x(),
        event.y(),
        event.angle(),
        event.radius()
    );
  }
}
