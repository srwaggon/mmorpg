package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.crafting.RecipesUpdatedEvent;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.net.OutboundMessage;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.utility.TypeHandler;

import java.util.List;

public class RecipesUpdatedTranslator implements TypeHandler<RecipesUpdatedEvent, List<OutboundMessage>> {

  private final ItemRegistry itemRegistry;

  public RecipesUpdatedTranslator(ItemRegistry itemRegistry) {this.itemRegistry = itemRegistry;}

  @Override
  public Class<RecipesUpdatedEvent> handledType() {
    return RecipesUpdatedEvent.class;
  }

  @Override
  public List<OutboundMessage> handle(RecipesUpdatedEvent event) {
    List<Packet.RecipeSummaryPacket> summaries = event.recipes().stream()
        .map(r -> Packet.RecipeSummaryPacket.from(r, itemRegistry))
        .toList();
    return List.of(OutboundMessage.toAll(new Packet.RecipesUpdatedPacket(summaries)));
  }
}
