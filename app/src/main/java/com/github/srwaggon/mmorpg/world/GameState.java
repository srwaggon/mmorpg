package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatDeliveredEvent;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.simulation.combat.Projectile;
import com.github.srwaggon.mmorpg.world.map.PlayerMapChangedEvent;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.github.srwaggon.mmorpg.net.Packet.GameEvent;

public class GameState {

  private final Map<WorldCoordinate, TileMap> mapsByCoordinate = new ConcurrentHashMap<>();
  private final Map<String, TileMap> maps = new ConcurrentHashMap<>();
  private final Map<String, Actor> actors = new ConcurrentHashMap<>();
  private final Map<String, Projectile> projectiles = new ConcurrentHashMap<>();
  private final Map<String, GroundItem> groundItems = new ConcurrentHashMap<>();

  private final List<GameEvent> pendingEvents = new ArrayList<>();
  private final List<ChatDeliveredEvent> pendingChatEvents = new ArrayList<>();
  private final List<DirectPacketEvent> pendingDirectPackets = new ArrayList<>();
  private final List<PlayerMapChangedEvent> pendingPlayerMapChangedEvents = new ArrayList<>();

  private Function<String, Optional<TileMap>> mapFaultHandler;

  public record DirectPacketEvent(String recipientActorId, Packet packet) {}

  public GameState() {
    this(id -> Optional.empty());
  }

  public GameState(Function<String, Optional<TileMap>> mapFaultHandler) {
    this.mapFaultHandler = mapFaultHandler != null ? mapFaultHandler : id -> Optional.empty();
  }

  public void setMapFaultHandler(Function<String, Optional<TileMap>> mapFaultHandler) {
    this.mapFaultHandler = mapFaultHandler != null ? mapFaultHandler : id -> Optional.empty();
  }

  public void addMap(TileMap map) {
    maps.put(map.id, map);
    map.getWorldCoordinate().ifPresent(coordinate -> mapsByCoordinate.put(coordinate, map));
  }

  public Optional<TileMap> getMap(String id) {
    return Optional.ofNullable(maps.get(id));
  }

  public Optional<TileMap> getOrLoadMap(String id) {
    if (id == null) {
      return Optional.empty();
    }
    Optional<TileMap> activeMap = getMap(id);
    if (activeMap.isPresent()) {
      return activeMap;
    }
    return mapFaultHandler.apply(id);
  }

  public Optional<TileMap> findMapAt(WorldCoordinate coordinate) {
    return Optional.ofNullable(mapsByCoordinate.get(coordinate));
  }

  public Collection<String> mapIds() {
    return maps.keySet();
  }

  public void removeMap(String mapId) {
    Optional.ofNullable(maps.get(mapId)).ifPresent(map -> {
      maps.remove(mapId);
      map.getWorldCoordinate().ifPresent(mapsByCoordinate::remove);
    });
  }

  public Collection<Actor> actors() {
    return actors.values();
  }

  public void addActor(Actor actor) {
    actors.put(actor.id, actor);
  }

  public Collection<Actor> actorsOnMap(String mapId) {
    return actors.values().stream().filter(actor -> actor.isOnMap(mapId)).toList();
  }

  public void removeActor(String actorId) {
    actors.remove(actorId);
  }

  public Optional<Actor> findActor(String id) {
    return Optional.ofNullable(actors.get(id));
  }

  public @NonNull List<Actor> getLivingActors() {
    return actors().stream()
        .filter(Actor::isAlive)
        .toList();
  }

  @NonNull
  public Map<String, List<Packet.ActorStatePacket>> actorsByMap() {
    return actors().stream()
        .filter(Actor::isAlive)
        .collect(Collectors.groupingBy(
            actor -> actor.mapId,
            Collectors.mapping(Packet.ActorStatePacket::from, Collectors.toList())));
  }

  public void addProjectile(Projectile projectile) {
    projectiles.put(projectile.id, projectile);
  }

  public void removeProjectile(String projectileId) {
    projectiles.remove(projectileId);
  }

  public Collection<Projectile> projectiles() {
    return projectiles.values();
  }

  @NonNull
  public Map<String, List<Packet.ProjectileStatePacket>> projectilesByMap() {
    return projectiles().stream()
        .collect(Collectors.groupingBy(
            projectile -> projectile.mapId,
            Collectors.mapping(Packet.ProjectileStatePacket::from, Collectors.toList())));
  }

  public void addGroundItem(GroundItem groundItem) {
    groundItems.put(groundItem.id(), groundItem);
  }

  public Optional<GroundItem> findGroundItem(String groundItemId) {
    return Optional.ofNullable(groundItems.get(groundItemId));
  }

  public Optional<GroundItem> removeGroundItem(String groundItemId) {
    return Optional.ofNullable(groundItems.remove(groundItemId));
  }

  public Collection<GroundItem> groundItems() {
    return groundItems.values();
  }

  public List<GroundItem> groundItemsOnMap(String mapId) {
    return groundItems.values().stream()
        .filter(groundItem -> groundItem.mapId().equals(mapId))
        .toList();
  }

  @NonNull
  public Map<String, List<Packet.GroundItemStatePacket>> groundItemsByMap() {
    return groundItems().stream()
        .collect(Collectors.groupingBy(
            GroundItem::mapId,
            Collectors.mapping(Packet.GroundItemStatePacket::from, Collectors.toList())));
  }

  @NonNull
  public Map<String, List<Packet.PropStatePacket>> propsByMap() {
    return maps.values().stream()
        .collect(Collectors.toMap(
            TileMap::id,
            tileMap -> tileMap.props().stream()
                .filter(Prop::isVisible)
                .map(Packet.PropStatePacket::from)
                .toList()
        ));
  }

  public void emit(GameEvent event) {
    pendingEvents.add(event);
  }

  public List<GameEvent> drainEvents() {
    List<GameEvent> gameEvents = List.copyOf(pendingEvents);
    pendingEvents.clear();
    return gameEvents;
  }

  public void emitChat(ChatDeliveredEvent event) {
    pendingChatEvents.add(event);
  }

  public List<ChatDeliveredEvent> drainChatEvents() {
    List<ChatDeliveredEvent> chatDeliveredEvents = List.copyOf(pendingChatEvents);
    pendingChatEvents.clear();
    return chatDeliveredEvents;
  }

  public void emitMapChange(PlayerMapChangedEvent playerMapChangedEvent) {
    pendingPlayerMapChangedEvents.add(playerMapChangedEvent);
  }

  public List<PlayerMapChangedEvent> drainPlayerMapChangedEvents() {
    List<PlayerMapChangedEvent> playerMapChangedEvents = List.copyOf(pendingPlayerMapChangedEvents);
    pendingPlayerMapChangedEvents.clear();
    return playerMapChangedEvents;
  }

  @NonNull
  public Map<String, List<GameEvent>> eventsByMap() {
    return drainEvents().stream()
        .collect(Collectors.groupingBy(GameEvent::mapId, Collectors.toList()));
  }

  public void emitToActor(String actorId, Packet packet) {
    if (actorId != null && packet != null) {
      pendingDirectPackets.add(new DirectPacketEvent(actorId, packet));
    }
  }

  public List<DirectPacketEvent> drainDirectPackets() {
    List<DirectPacketEvent> drained = List.copyOf(pendingDirectPackets);
    pendingDirectPackets.clear();
    return drained;
  }
}
