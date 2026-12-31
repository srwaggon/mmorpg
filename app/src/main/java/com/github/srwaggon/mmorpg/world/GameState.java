package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.simulation.combat.Projectile;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class GameState {

  private final Map<WorldCoordinate, TileMap> mapsByCoordinate = new ConcurrentHashMap<>();
  private final Map<String, TileMap> maps = new ConcurrentHashMap<>();
  private final Map<String, Actor> actors = new ConcurrentHashMap<>();
  private final Map<String, Projectile> projectiles = new ConcurrentHashMap<>();
  private final Map<String, GroundItem> groundItems = new ConcurrentHashMap<>();

  private final List<Object> pendingDomainEvents = new ArrayList<>();

  public void emit(Object event) {
    if (event != null) {
      pendingDomainEvents.add(event);
    }
  }

  public List<Object> drainDomainEvents() {
    List<Object> events = List.copyOf(pendingDomainEvents);
    pendingDomainEvents.clear();
    return events;
  }

  private Function<String, Optional<TileMap>> mapFaultHandler;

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

  public Collection<TileMap> maps() {
    return maps.values();
  }

  public void removeMap(String mapId) {
    Optional.ofNullable(maps.get(mapId)).ifPresent(map -> {
      maps.remove(mapId);
      map.getWorldCoordinate().ifPresent(mapsByCoordinate::remove);
    });
  }

  public void purgeMapEntities(String mapId) {
    actors.values().removeIf(actor -> actor.isOnMap(mapId));
    projectiles.values().removeIf(projectile -> projectile.isOnMap(mapId));
    groundItems.values().removeIf(groundItem -> groundItem.isOnMap(mapId));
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

  public void addProjectile(Projectile projectile) {
    projectiles.put(projectile.id, projectile);
  }

  public void removeProjectile(String projectileId) {
    projectiles.remove(projectileId);
  }

  public Collection<Projectile> projectiles() {
    return projectiles.values();
  }

  public Collection<Projectile> projectilesOnMap(String mapId) {
    return projectiles.values().stream().filter(projectile -> projectile.isOnMap(mapId)).toList();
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

  public void removeExpiredGroundItems(long nowMs) {
    groundItems.values().removeIf(item -> item.isExpired(nowMs));
  }
}
