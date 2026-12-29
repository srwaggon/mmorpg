package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.net.OutboundMessage;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionEvent;

import java.util.List;

public class StationChangedTranslator implements TypeHandler<PropSessionEvent.StationChanged, List<OutboundMessage>> {
  @Override
  public Class<PropSessionEvent.StationChanged> handledType() {
    return PropSessionEvent.StationChanged.class;
  }

  @Override
  public List<OutboundMessage> handle(PropSessionEvent.StationChanged event) {
    return List.of(OutboundMessage.toPlayer(
        event.recipientActorId(),
        new Packet.StationStatePacket(event.propId(), event.stationType(), event.tier(), event.displayName())
    ));
  }
}
