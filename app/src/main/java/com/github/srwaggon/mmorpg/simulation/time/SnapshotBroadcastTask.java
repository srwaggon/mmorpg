package com.github.srwaggon.mmorpg.simulation.time;

import com.github.srwaggon.mmorpg.world.GameState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.github.srwaggon.mmorpg.net.Packet.ActorStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import static com.github.srwaggon.mmorpg.net.Packet.ProjectileStatePacket;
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
  }

  private Map<String, WorldStatePacket> buildSnapshotByMap(GameState gameState) {
    Map<String, List<ActorStatePacket>> actorsByMap = gameState.actorsByMap();
    Map<String, List<ProjectileStatePacket>> projectilesByMap = gameState.projectilesByMap();
    Map<String, List<GameEvent>> eventsByMap = gameState.eventsByMap();

    Map<String, WorldStatePacket> snapshots = new HashMap<>();
    for (String mapId : gameState.mapIds()) {

      snapshots.put(
          mapId,
          new WorldStatePacket(
              mapId,
              actorsByMap.getOrDefault(mapId, List.of()),
              projectilesByMap.getOrDefault(mapId, List.of()),
              eventsByMap.getOrDefault(mapId, List.of())
          ));
    }

    return snapshots;
  }
}
