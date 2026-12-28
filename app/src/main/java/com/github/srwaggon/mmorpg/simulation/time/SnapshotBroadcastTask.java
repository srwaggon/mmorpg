package com.github.srwaggon.mmorpg.simulation.time;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.Packet.GroundItemStatePacket;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.github.srwaggon.mmorpg.net.Packet.ActorStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import static com.github.srwaggon.mmorpg.net.Packet.InventoryStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.ProjectileStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.PropStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.WorldStatePacket;

public class SnapshotBroadcastTask implements TickTask {

  private final Broadcaster broadcaster;

  public SnapshotBroadcastTask(
      Broadcaster broadcaster
  ) {
    this.broadcaster = broadcaster;
  }

  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    gameState.drainPlayerMapChangedEvents()
        .forEach(event ->
            broadcaster.sendMapData(event.playerId(), event.destinationMap()));

    broadcaster.broadcastByMap(buildSnapshotByMap(gameState));
    broadcaster.deliverChat(gameState.drainChatEvents());
    gameState.drainDirectPackets()
        .forEach(event -> broadcaster.sendPacket(event.recipientActorId(), event.packet()));

    flushDirtyInventories(gameState);
  }

  private void flushDirtyInventories(GameState gameState) {
    for (Actor actor : gameState.actors()) {
      if (actor.isPlayerActor() && actor.inventoryDirty) {
        actor.inventoryDirty = false;
        broadcaster.sendInventoryState(actor.id, InventoryStatePacket.from(actor));
      }
    }
  }

  private Map<String, WorldStatePacket> buildSnapshotByMap(GameState gameState) {
    Map<String, List<ActorStatePacket>> actorsByMap = gameState.actorsByMap();
    Map<String, List<ProjectileStatePacket>> projectilesByMap = gameState.projectilesByMap();
    Map<String, List<GroundItemStatePacket>> groundItemsByMap = gameState.groundItemsByMap();
    Map<String, List<PropStatePacket>> propsByMap = gameState.propsByMap();
    Map<String, List<GameEvent>> eventsByMap = gameState.eventsByMap();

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
          ));
    }

    return snapshots;
  }
}
