package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.net.Packet.ActorStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.net.Packet.GroundItemStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.InventoryStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.ProjectileStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.PropStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.WorldStatePacket;
import com.github.srwaggon.mmorpg.simulation.time.TickTask;
import com.github.srwaggon.mmorpg.utility.HandlerRegistry;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SnapshotBroadcastTask implements TickTask {

  private final Broadcaster broadcaster;
  private final DomainEventTranslator eventTranslator;

  public SnapshotBroadcastTask(
      Broadcaster broadcaster,
      DomainEventTranslator eventTranslator
  ) {
    this.broadcaster = broadcaster;
    this.eventTranslator = eventTranslator;
  }

  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    List<OutboundDelivery> deliveries = gameState.drainDomainEvents().stream()
        .flatMap(event -> eventTranslator.translate(event).stream())
        .toList();

    List<GameEvent> mapSnapshotEvents = new ArrayList<>();
    List<Runnable> postSnapshotActions = new ArrayList<>();

    HandlerRegistry<OutboundDelivery, Void> router = HandlerRegistry.<OutboundDelivery, Void>builder()
        .register(TypeHandler.of(OutboundDelivery.PreSnapshotToPlayers.class, d -> {
          d.recipientActorIds().forEach(id -> broadcaster.sendPacket(id, d.packet()));
          return null;
        }))
        .register(TypeHandler.of(OutboundDelivery.InMapSnapshot.class, d -> {
          mapSnapshotEvents.add(d.event());
          return null;
        }))
        .register(TypeHandler.of(OutboundDelivery.ToPlayers.class, d -> {
          postSnapshotActions.add(() ->
              d.recipientActorIds().forEach(id -> broadcaster.sendPacket(id, d.packet())));
          return null;
        }))
        .register(TypeHandler.of(OutboundDelivery.ToAllPlayers.class, d -> {
          postSnapshotActions.add(() ->
              gameState.actors().stream()
                  .filter(Actor::isPlayerActor)
                  .forEach(actor -> broadcaster.sendPacket(actor.id, d.packet())));
          return null;
        }))
        .build();

    deliveries.forEach(router::dispatch);

    broadcaster.broadcastByMap(buildSnapshotByMap(gameState, mapSnapshotEvents));

    postSnapshotActions.forEach(Runnable::run);
    flushDirtyInventories(gameState);
  }

  private void flushDirtyInventories(GameState gameState) {
    for (Actor actor : gameState.actors()) {
      if (actor.isPlayerActor() && actor.inventoryDirty) {
        actor.inventoryDirty = false;
        broadcaster.sendPacket(actor.id, InventoryStatePacket.from(actor));
      }
    }
  }

  private Map<String, WorldStatePacket> buildSnapshotByMap(
      GameState gameState,
      List<GameEvent> snapshotEvents
  ) {
    Map<String, List<ActorStatePacket>> actorsByMap = gameState.actors().stream()
        .filter(Actor::isAlive)
        .collect(Collectors.groupingBy(
            actor -> actor.mapId,
            Collectors.mapping(ActorStatePacket::from, Collectors.toList())
        ));

    Map<String, List<ProjectileStatePacket>> projectilesByMap = gameState.projectiles().stream()
        .collect(Collectors.groupingBy(
            projectile -> projectile.mapId,
            Collectors.mapping(ProjectileStatePacket::from, Collectors.toList())
        ));

    Map<String, List<GroundItemStatePacket>> groundItemsByMap = gameState.groundItems().stream()
        .collect(Collectors.groupingBy(
            GroundItem::mapId,
            Collectors.mapping(GroundItemStatePacket::from, Collectors.toList())
        ));

    Map<String, List<PropStatePacket>> propsByMap = gameState.maps().stream()
        .collect(Collectors.toMap(
            TileMap::id,
            tileMap -> tileMap.props().stream()
                .filter(Prop::isVisible)
                .map(PropStatePacket::from)
                .toList()
        ));

    Map<String, List<GameEvent>> eventsByMap = snapshotEvents.stream()
        .collect(Collectors.groupingBy(GameEvent::mapId, Collectors.toList()));

    Map<String, WorldStatePacket> snapshots = new HashMap<>();
    for (String mapId : gameState.mapIds()) {
      snapshots.put(
          mapId,
          new WorldStatePacket(
              mapId,
              actorsByMap.getOrDefault(mapId, List.of()),
              projectilesByMap.getOrDefault(mapId, List.of()),
              groundItemsByMap.getOrDefault(mapId, List.of()),
              propsByMap.getOrDefault(mapId, List.of()),
              eventsByMap.getOrDefault(mapId, List.of())
          )
      );
    }

    return snapshots;
  }
}
