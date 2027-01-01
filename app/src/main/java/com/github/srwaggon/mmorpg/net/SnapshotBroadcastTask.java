package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.net.OutboundMessage.Audience;
import com.github.srwaggon.mmorpg.net.OutboundMessage.DeliveryStage;
import com.github.srwaggon.mmorpg.net.OutboundMessage.Payload;
import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.actor.net.ActorStatePacket;
import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;
import com.github.srwaggon.mmorpg.item.ground.net.GroundItemStatePacket;
import com.github.srwaggon.mmorpg.item.inventory.net.InventoryStatePacket;
import com.github.srwaggon.mmorpg.simulation.combat.net.ProjectileStatePacket;
import com.github.srwaggon.mmorpg.prop.net.PropStatePacket;
import com.github.srwaggon.mmorpg.world.net.WorldStatePacket;
import com.github.srwaggon.mmorpg.simulation.time.TickTask;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.prop.Prop;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class SnapshotBroadcastTask implements TickTask {

  private final Broadcaster broadcaster;
  private final DomainEventTranslator eventTranslator;

  public SnapshotBroadcastTask(
      Broadcaster broadcaster,
      DomainEventTranslator eventTranslator
  ) {
    this.broadcaster = Objects.requireNonNull(broadcaster);
    this.eventTranslator = Objects.requireNonNull(eventTranslator);
  }

  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    Map<DeliveryStage, List<OutboundMessage>> byStage = gameState.drainDomainEvents().stream()
        .flatMap(event -> eventTranslator.translate(event).stream())
        .collect(Collectors.groupingBy(
            OutboundMessage::stage,
            () -> new EnumMap<>(DeliveryStage.class),
            Collectors.toList()
        ));

    deliverStandalone(byStage.getOrDefault(DeliveryStage.BEFORE_SNAPSHOT, List.of()));

    List<GameEventPacket> snapshotEvents = byStage.getOrDefault(DeliveryStage.IN_SNAPSHOT, List.of()).stream()
        .map(OutboundMessage::payload)
        .filter(Payload.SnapshotEvent.class::isInstance)
        .map(p -> ((Payload.SnapshotEvent) p).event())
        .toList();

    broadcaster.broadcastByMap(buildSnapshotByMap(gameState, snapshotEvents, nowMs));

    deliverStandalone(byStage.getOrDefault(DeliveryStage.AFTER_SNAPSHOT, List.of()));
    flushDirtyInventories(gameState);
  }

  private void deliverStandalone(List<OutboundMessage> messages) {
    for (OutboundMessage message : messages) {
      if (!(message.payload() instanceof Payload.Standalone(Packet packet))) {
        continue;
      }
      switch (message.audience()) {
        case Audience.Direct(List<String> playerIds) -> broadcaster.sendToPlayers(playerIds, packet);
        case Audience.MapScope(String mapId) -> broadcaster.sendToMap(mapId, packet);
        case Audience.Global() -> broadcaster.sendToAll(packet);
      }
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
      List<GameEventPacket> snapshotEvents,
      long nowMs
  ) {
    Map<String, List<ActorStatePacket>> actorsByMap = gameState.actors().stream()
        .filter(Actor::isAlive)
        .collect(Collectors.groupingBy(
            actor -> actor.mapId,
            Collectors.mapping(actor -> ActorStatePacket.from(actor, nowMs), Collectors.toList())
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

    Map<String, List<GameEventPacket>> eventsByMap = snapshotEvents.stream()
        .collect(Collectors.groupingBy(GameEventPacket::mapId, Collectors.toList()));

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
