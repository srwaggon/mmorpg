package com.github.srwaggon.mmorpg.prop.net;

import com.github.srwaggon.mmorpg.net.OutboundMessage;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.prop.PropDefinitionsUpdatedEvent;

import java.util.List;

public class PropDefinitionsUpdatedTranslator implements TypeHandler<PropDefinitionsUpdatedEvent, List<OutboundMessage>> {

  @Override
  public Class<PropDefinitionsUpdatedEvent> handledType() {
    return PropDefinitionsUpdatedEvent.class;
  }

  @Override
  public List<OutboundMessage> handle(PropDefinitionsUpdatedEvent event) {
    return List.of(OutboundMessage.toAll(new PropDefinitionsUpdatedPacket(event.definitions())));
  }
}
