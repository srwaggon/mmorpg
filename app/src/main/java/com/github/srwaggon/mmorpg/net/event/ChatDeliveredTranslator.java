package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.chat.ChatDeliveredEvent;
import com.github.srwaggon.mmorpg.net.OutboundMessage;
import com.github.srwaggon.mmorpg.utility.TypeHandler;

import java.util.List;

public record ChatDeliveredTranslator() implements TypeHandler<ChatDeliveredEvent, List<OutboundMessage>> {

  @Override
  public Class<ChatDeliveredEvent> handledType() {
    return ChatDeliveredEvent.class;
  }

  @Override
  public List<OutboundMessage> handle(ChatDeliveredEvent event) {
    return List.of(OutboundMessage.toPlayers(event.recipientActorIds(), event.message()));
  }
}
