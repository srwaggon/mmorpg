package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.net.event.AttackBlockedPacketMapper;
import com.github.srwaggon.mmorpg.net.event.AttackParriedPacketMapper;
import com.github.srwaggon.mmorpg.net.event.DamageDealtPacketMapper;
import com.github.srwaggon.mmorpg.net.event.MapSpawnsUpdatedPacketMapper;
import com.github.srwaggon.mmorpg.net.event.SlashPacketMapper;
import com.github.srwaggon.mmorpg.net.event.TileUpdatedPacketMapper;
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
        new SlashPacketMapper(),
        new AttackBlockedPacketMapper(),
        new DamageDealtPacketMapper(),
        new AttackParriedPacketMapper(),
        new TileUpdatedPacketMapper(),
        new MapSpawnsUpdatedPacketMapper()
    ));
  }
}
