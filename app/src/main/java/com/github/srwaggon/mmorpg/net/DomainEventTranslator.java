package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.chat.ChatDeliveredEvent;
import com.github.srwaggon.mmorpg.crafting.RecipesUpdatedEvent;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.net.Packet.MapDataPacket;
import com.github.srwaggon.mmorpg.net.Packet.PropDefinitionsUpdatedPacket;
import com.github.srwaggon.mmorpg.net.Packet.RecipeSummaryPacket;
import com.github.srwaggon.mmorpg.net.Packet.RecipesUpdatedPacket;
import com.github.srwaggon.mmorpg.net.event.AttackBlockedPacketMapper;
import com.github.srwaggon.mmorpg.net.event.AttackParriedPacketMapper;
import com.github.srwaggon.mmorpg.net.event.DamageDealtPacketMapper;
import com.github.srwaggon.mmorpg.net.event.MapSpawnsUpdatedPacketMapper;
import com.github.srwaggon.mmorpg.net.event.PropSessionEventTranslators;
import com.github.srwaggon.mmorpg.net.event.SlashPacketMapper;
import com.github.srwaggon.mmorpg.net.event.TileUpdatedPacketMapper;
import com.github.srwaggon.mmorpg.utility.HandlerRegistry;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.WorldEvent;
import com.github.srwaggon.mmorpg.world.map.PlayerMapChangedEvent;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.PropDefinitionsUpdatedEvent;

import java.util.List;

public class DomainEventTranslator {

  private final HandlerRegistry<Object, List<OutboundDelivery>> registry;

  public DomainEventTranslator(ItemRegistry itemRegistry) {
    HandlerRegistry.Builder<Object, List<OutboundDelivery>> builder = HandlerRegistry.builder();

    registerWorldEventMappers(builder, List.of(
        new SlashPacketMapper(),
        new AttackBlockedPacketMapper(),
        new DamageDealtPacketMapper(),
        new AttackParriedPacketMapper(),
        new TileUpdatedPacketMapper(),
        new MapSpawnsUpdatedPacketMapper()
    ));

    registerTranslators(builder, PropSessionEventTranslators.all());

    builder.register(TypeHandler.of(ChatDeliveredEvent.class, event ->
        List.of(OutboundDelivery.ToPlayers.of(event.recipientActorIds(), event.message()))
    ));

    builder.register(TypeHandler.of(PlayerMapChangedEvent.class, event -> {
      TileMap destination = event.destinationMap();
      return List.of(OutboundDelivery.PreSnapshotToPlayers.of(
          event.playerId(),
          new MapDataPacket(
              destination.id,
              TileMap.TILE_SIZE,
              destination.getWorldCoordinate().orElse(null),
              destination.tiles(),
              destination.spawns()
          )
      ));
    }));

    builder.register(TypeHandler.of(PropDefinitionsUpdatedEvent.class, event ->
        List.of(new OutboundDelivery.ToAllPlayers(
            new PropDefinitionsUpdatedPacket(event.definitions())
        ))
    ));

    builder.register(TypeHandler.of(RecipesUpdatedEvent.class, event -> {
      List<RecipeSummaryPacket> summaries = event.recipes().stream()
          .map(r -> RecipeSummaryPacket.from(r, itemRegistry))
          .toList();
      return List.of(new OutboundDelivery.ToAllPlayers(new RecipesUpdatedPacket(summaries)));
    }));

    this.registry = builder.build();
  }

  public List<OutboundDelivery> translate(Object domainEvent) {
    return registry.dispatch(domainEvent).orElse(List.of());
  }

  private static <E extends WorldEvent> TypeHandler<E, List<OutboundDelivery>> wrapWorldEventMapper(
      TypeHandler<E, GameEvent> mapper
  ) {
    return TypeHandler.of(mapper.handledType(), event -> {
      GameEvent packet = mapper.handle(event);
      return packet == null ? List.of() : List.of(new OutboundDelivery.InMapSnapshot(packet));
    });
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void registerWorldEventMappers(
      HandlerRegistry.Builder<Object, List<OutboundDelivery>> builder,
      List<TypeHandler<? extends WorldEvent, GameEvent>> mappers
  ) {
    for (TypeHandler mapper : mappers) {
      builder.register(wrapWorldEventMapper(mapper));
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void registerTranslators(
      HandlerRegistry.Builder<Object, List<OutboundDelivery>> builder,
      List<TypeHandler<?, List<OutboundDelivery>>> handlers
  ) {
    for (TypeHandler handler : handlers) {
      builder.register(handler);
    }
  }
}
