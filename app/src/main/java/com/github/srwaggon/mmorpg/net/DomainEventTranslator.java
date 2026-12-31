package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.simulation.combat.net.AttackBlockedTranslator;
import com.github.srwaggon.mmorpg.simulation.combat.net.AttackParriedTranslator;
import com.github.srwaggon.mmorpg.chat.net.ChatDeliveredTranslator;
import com.github.srwaggon.mmorpg.world.prop.container.net.ContainerClosedTranslator;
import com.github.srwaggon.mmorpg.world.prop.container.net.ContainerUpdatedTranslator;
import com.github.srwaggon.mmorpg.simulation.combat.net.DamageDealtTranslator;
import com.github.srwaggon.mmorpg.world.map.net.MapSpawnsUpdatedTranslator;
import com.github.srwaggon.mmorpg.world.map.net.PlayerMapChangedTranslator;
import com.github.srwaggon.mmorpg.world.prop.net.PropDefinitionsUpdatedTranslator;
import com.github.srwaggon.mmorpg.crafting.net.RecipesUpdatedTranslator;
import com.github.srwaggon.mmorpg.simulation.combat.net.SlashPerformedTranslator;
import com.github.srwaggon.mmorpg.world.prop.station.net.StationChangedTranslator;
import com.github.srwaggon.mmorpg.world.map.tile.net.TileUpdatedTranslator;
import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;
import com.github.srwaggon.mmorpg.utility.HandlerRegistry;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.GameEvent;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class DomainEventTranslator {

  private final HandlerRegistry<Object, List<OutboundMessage>> registry;

  public DomainEventTranslator(ItemRegistry itemRegistry) {
    HandlerRegistry.Builder<Object, List<OutboundMessage>> builder = HandlerRegistry.builder();

    Stream.<TypeHandler<? extends GameEvent, GameEventPacket>>of(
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

  private static <E extends GameEvent> TypeHandler<E, List<OutboundMessage>> wrapWorldEventMapper(
      TypeHandler<E, GameEventPacket> mapper
  ) {
    return TypeHandler.of(mapper.handledType(), event ->
        Optional.ofNullable(mapper.handle(event))
            .map(OutboundMessage::inMapSnapshot)
            .map(List::of)
            .orElse(List.of()));
  }

}
