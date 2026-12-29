package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.net.event.AttackBlockedTranslator;
import com.github.srwaggon.mmorpg.net.event.AttackParriedTranslator;
import com.github.srwaggon.mmorpg.net.event.DamageDealtTranslator;
import com.github.srwaggon.mmorpg.net.event.MapSpawnsUpdatedTranslator;
import com.github.srwaggon.mmorpg.net.event.SlashPerformedTranslator;
import com.github.srwaggon.mmorpg.net.event.TileUpdatedTranslator;
import com.github.srwaggon.mmorpg.utility.HandlerRegistry;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.WorldEvent;

import java.util.List;
import java.util.Optional;

public class WorldEventPacketMapper {

  private final HandlerRegistry<WorldEvent, GameEvent> registry;

  public WorldEventPacketMapper(List<TypeHandler<? extends WorldEvent, GameEvent>> handlers) {
    this.registry = HandlerRegistry.<WorldEvent, GameEvent>builder()
        .registerAll(handlers)
        .build();
  }

  public Optional<GameEvent> toPacket(WorldEvent event) {
    return registry.dispatch(event);
  }

  public static WorldEventPacketMapper defaultMapper() {
    return new WorldEventPacketMapper(List.of(
        new SlashPerformedTranslator(),
        new AttackBlockedTranslator(),
        new DamageDealtTranslator(),
        new AttackParriedTranslator(),
        new TileUpdatedTranslator(),
        new MapSpawnsUpdatedTranslator()
    ));
  }
}
