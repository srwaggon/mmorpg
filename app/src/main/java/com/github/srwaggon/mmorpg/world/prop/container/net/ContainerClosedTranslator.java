package com.github.srwaggon.mmorpg.world.prop.container.net;

import com.github.srwaggon.mmorpg.net.OutboundMessage;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionEvent;

import java.util.List;

public class ContainerClosedTranslator implements TypeHandler<PropSessionEvent.ContainerClosed, List<OutboundMessage>> {
  @Override
  public Class<PropSessionEvent.ContainerClosed> handledType() {
    return PropSessionEvent.ContainerClosed.class;
  }

  @Override
  public List<OutboundMessage> handle(PropSessionEvent.ContainerClosed event) {
    return List.of(OutboundMessage.toPlayer(
        event.recipientActorId(),
        new ContainerClosedPacket(event.propId())
    ));
  }
}
