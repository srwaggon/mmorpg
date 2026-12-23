package com.github.srwaggon.mmorpg.simulation;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.combat.Projectile;
import com.github.srwaggon.mmorpg.combat.ProjectileSystem;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.MapTransitionSystem;
import com.github.srwaggon.mmorpg.world.TileMap;

import org.jspecify.annotations.NonNull;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import static com.github.srwaggon.mmorpg.net.Packet.*;
import static com.github.srwaggon.mmorpg.net.Packet.ActorStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import static com.github.srwaggon.mmorpg.net.Packet.WorldStatePacket;

public class GameLoop {

  private final GameState gameState;
  private final Movement movement;
  private final ProjectileSystem projectileSystem;
  private final MapTransitionSystem mapTransitionSystem;
  private final Broadcaster broadcaster;
  private final BiConsumer<String, TileMap> onPlayerMapChanged;
  private final Clock clock;
  private final float dtSeconds;
  private final List<PeriodicTask> periodicTasks = new ArrayList<>();

  public GameLoop(
      GameState gameState,
      Movement movement,
      ProjectileSystem projectileSystem,
      MapTransitionSystem mapTransitionSystem,
      Broadcaster broadcaster,
      BiConsumer<String, TileMap> onPlayerMapChanged,
      Clock clock,
      float tickRateMs
  ) {
    this.gameState = gameState;
    this.movement = movement;
    this.projectileSystem = projectileSystem;
    this.mapTransitionSystem = mapTransitionSystem;
    this.broadcaster = broadcaster;
    this.onPlayerMapChanged = onPlayerMapChanged;
    this.clock = clock;
    this.dtSeconds = tickRateMs / 1000f;
  }

  public void tick() {
    long nowMs = clock.millis();

    for (Actor actor : gameState.actors()) {
      boolean respawnedOnNewMap = actor.updateController(gameState, nowMs);
      if (respawnedOnNewMap) {
        gameState.getMap(actor.mapId).ifPresent(map -> onPlayerMapChanged.accept(actor.id, map));
      }
    }
    movement.apply(gameState, dtSeconds);
    projectileSystem.update(gameState, dtSeconds, nowMs);
    mapTransitionSystem.processTransition(gameState);

    broadcaster.broadcastByMap(buildSnapshotByMap());
    broadcaster.deliverChat(gameState.drainChatEvents());

    periodicTasks.forEach(periodicTask -> periodicTask.update(nowMs));
  }

  public void addPeriodTask(PeriodicTask periodicTask) {
    periodicTasks.add(periodicTask);
  }

  public GameLoop withPeriodicTask(PeriodicTask periodicTask) {
    addPeriodTask(periodicTask);
    return this;
  }

  private Map<String, WorldStatePacket> buildSnapshotByMap() {
    Map<String, List<ActorStatePacket>> actorsByMap = actorsByMap();

    Map<String, List<ProjectileStatePacket>> projectilesByMap = projectilesByMap();

    Map<String, List<GameEvent>> eventsByMap = eventsByMap();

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

  private @NonNull Map<String, List<ActorStatePacket>> actorsByMap() {
    return gameState.actors().stream()
        .filter(Actor::isAlive)
        .collect(Collectors.groupingBy(
            actor -> actor.mapId,
            Collectors.mapping(this::toActorState, Collectors.toList())));
  }

  private Map<String, List<ProjectileStatePacket>> projectilesByMap() {
    return gameState.projectiles().stream()
        .collect(Collectors.groupingBy(
            projectile -> projectile.mapId,
            Collectors.mapping(this::toProjectileState, Collectors.toList())));
  }

  private @NonNull Map<String, List<GameEvent>> eventsByMap() {
    return gameState.drainEvents().stream()
        .collect(Collectors.groupingBy(GameEvent::mapId, Collectors.toList()));
  }

  private ActorStatePacket toActorState(Actor actor) {
    return new ActorStatePacket(
        actor.id,
        actor.name,
        actor.color,
        actor.factions.factionIds(),
        Math.round(actor.x),
        Math.round(actor.y),
        Math.round(actor.width),
        Math.round(actor.height),
        actor.spriteId,
        Math.round(actor.renderWidth),
        Math.round(actor.renderHeight),
        actor.spriteAnchor,
        actor.facing,
        actor.hitPoints,
        actor.hitPointsMaximum,
        actor.isAlive(),
        actor.targetActorId
    );
  }

  private ProjectileStatePacket toProjectileState(Projectile projectile) {
    return new ProjectileStatePacket(
        projectile.id,
        projectile.spriteId,
        Math.round(projectile.renderWidth),
        Math.round(projectile.renderHeight),
        projectile.facing,
        Math.round(projectile.x),
        Math.round(projectile.y),
        Math.round(projectile.width),
        Math.round(projectile.height)
    );
  }
}
