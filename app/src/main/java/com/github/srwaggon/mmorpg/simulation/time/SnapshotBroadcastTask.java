package com.github.srwaggon.mmorpg.simulation.time;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.net.DomainEventTranslator;
import com.github.srwaggon.mmorpg.net.OutboundDelivery;
import com.github.srwaggon.mmorpg.net.Packet.ActorStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.net.Packet.GroundItemStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.InventoryStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.MapDataPacket;
import com.github.srwaggon.mmorpg.net.Packet.ProjectileStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.PropStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.WorldStatePacket;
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
    List<OutboundDelivery> postSnapshotDeliveries = new ArrayList<>();

    for (OutboundDelivery delivery : deliveries) {
      if (delivery instanceof OutboundDelivery.ToMapSnapshot(GameEvent event)) {
        mapSnapshotEvents.add(event);
      } else if (delivery instanceof OutboundDelivery.ToPlayers toPlayers
          && toPlayers.packet() instanceof MapDataPacket) {
        deliver(gameState, delivery);
      } else {
        postSnapshotDeliveries.add(delivery);
      }
    }

    broadcaster.broadcastByMap(buildSnapshotByMap(gameState, mapSnapshotEvents));

    for (OutboundDelivery delivery : postSnapshotDeliveries) {
      deliver(gameState, delivery);
    }

    flushDirtyInventories(gameState);
  }

  private void deliver(GameState gameState, OutboundDelivery delivery) {
    switch (delivery) {
      case OutboundDelivery.ToPlayers(List<String> recipientIds, var packet) -> {
        for (String recipientId : recipientIds) {
          broadcaster.sendPacket(recipientId, packet);
        }
      }
      case OutboundDelivery.ToAllPlayers(var packet) -> {
        for (Actor actor : gameState.actors()) {
          if (actor.isPlayerActor()) {
            broadcaster.sendPacket(actor.id, packet);
          }
        }
      }
      case OutboundDelivery.ToMapSnapshot ignored -> {}
    }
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
