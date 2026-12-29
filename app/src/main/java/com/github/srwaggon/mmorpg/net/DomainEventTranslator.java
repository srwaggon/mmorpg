package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.net.event.AttackBlockedTranslator;
import com.github.srwaggon.mmorpg.net.event.AttackParriedTranslator;
import com.github.srwaggon.mmorpg.net.event.ChatDeliveredTranslator;
import com.github.srwaggon.mmorpg.net.event.ContainerClosedTranslator;
import com.github.srwaggon.mmorpg.net.event.ContainerUpdatedTranslator;
import com.github.srwaggon.mmorpg.net.event.DamageDealtTranslator;
import com.github.srwaggon.mmorpg.net.event.MapSpawnsUpdatedTranslator;
import com.github.srwaggon.mmorpg.net.event.PlayerMapChangedTranslator;
import com.github.srwaggon.mmorpg.net.event.PropDefinitionsUpdatedTranslator;
import com.github.srwaggon.mmorpg.net.event.RecipesUpdatedTranslator;
import com.github.srwaggon.mmorpg.net.event.SlashPerformedTranslator;
import com.github.srwaggon.mmorpg.net.event.StationChangedTranslator;
import com.github.srwaggon.mmorpg.net.event.TileUpdatedTranslator;
import com.github.srwaggon.mmorpg.utility.HandlerRegistry;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.WorldEvent;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class DomainEventTranslator {

  private final HandlerRegistry<Object, List<OutboundMessage>> registry;

  public DomainEventTranslator(ItemRegistry itemRegistry) {
    HandlerRegistry.Builder<Object, List<OutboundMessage>> builder = HandlerRegistry.builder();

    Stream.<TypeHandler<? extends WorldEvent, GameEvent>>of(
            new SlashPerformedTranslator(),
            new AttackBlockedTranslator(),
            new DamageDealtTranslator(),
            new AttackParriedTranslator(),
            new TileUpdatedTranslator(),
            new MapSpawnsUpdatedTranslator()
        )
        .map(DomainEventTranslator::wrapWorldEventMapper)
        .toList()
        .forEach(builder::register);

    List.<TypeHandler<?, List<OutboundMessage>>>of(
        new ContainerUpdatedTranslator(),
        new ContainerClosedTranslator(),
        new StationChangedTranslator(),
        new ChatDeliveredTranslator(),
        new PlayerMapChangedTranslator(),
        new PropDefinitionsUpdatedTranslator(),
        new RecipesUpdatedTranslator(itemRegistry)
    ).forEach(builder::register);

    this.registry = builder.build();
  }

  public List<OutboundMessage> translate(Object domainEvent) {
    return registry.dispatch(domainEvent).orElse(List.of());
  }

  private static <E extends WorldEvent> TypeHandler<E, List<OutboundMessage>> wrapWorldEventMapper(
      TypeHandler<E, GameEvent> mapper
  ) {
    return TypeHandler.of(mapper.handledType(), event ->
        Optional.ofNullable(mapper.handle(event))
            .map(OutboundMessage::inMapSnapshot)
            .map(List::of)
            .orElse(List.of()));
  }

}
