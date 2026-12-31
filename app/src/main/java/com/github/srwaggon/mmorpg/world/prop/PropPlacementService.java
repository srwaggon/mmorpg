package com.github.srwaggon.mmorpg.world.prop;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SimpleSizedMovable;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Sized;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.prop.container.PropContainerInitializer;
import com.github.srwaggon.mmorpg.world.prop.collision.CollisionProfile;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PropPlacementService {

  public record PlacementRequest(
      String propDefinitionId,
      @Nullable String ownerActorId,
      boolean ephemeral,
      @Nullable Long ttlMs,
      int maxActivePerOwner,
      boolean snapToTileCenter,
      boolean requireWalkableTile,
      boolean blockIfSolidOverlap
  ) {}

  public sealed interface PlacementResult {
    record Placed(Prop prop) implements PlacementResult {}
    record Rejected(String reason) implements PlacementResult {}
  }

  private final PropRegistry propRegistry;
  private final PropContainerInitializer containerInitializer;

  public PropPlacementService(
      PropRegistry propRegistry,
      PropContainerInitializer containerInitializer
  ) {
    this.propRegistry = Objects.requireNonNull(propRegistry);
    this.containerInitializer = Objects.requireNonNull(containerInitializer);
  }

  public PlacementResult tryPlaceInFrontOf(
      GameState gameState,
      Actor placer,
      float forwardDistancePixels,
      PlacementRequest request,
      long nowMs
  ) {
    if (placer == null || !placer.isAlive() || placer.mapId == null) {
      return new PlacementResult.Rejected("Cannot place object right now.");
    }
    float targetX = placer.centerX() + placer.facing.stepX * forwardDistancePixels;
    float targetY = placer.centerY() + placer.facing.stepY * forwardDistancePixels;
    return tryPlaceAt(gameState, placer.mapId, targetX, targetY, request, nowMs);
  }

  public PlacementResult tryPlaceAt(
      GameState gameState,
      String mapId,
      float rawX,
      float rawY,
      PlacementRequest request,
      long nowMs
  ) {
    Optional<TileMap> mapOpt = gameState.getMap(mapId);
    if (mapOpt.isEmpty()) {
      return new PlacementResult.Rejected("Invalid map.");
    }
    Optional<PropDefinition> defOpt = propRegistry.findById(request.propDefinitionId());
    if (defOpt.isEmpty()) {
      return new PlacementResult.Rejected("Unknown prop definition: " + request.propDefinitionId());
    }

    TileMap tileMap = mapOpt.get();
    PropDefinition definition = defOpt.get();

    float x = request.snapToTileCenter()
        ? ((int) Math.floor(rawX / TileMap.TILE_SIZE)) * TileMap.TILE_SIZE + (TileMap.TILE_SIZE / 2f)
        : rawX;
    float y = request.snapToTileCenter()
        ? ((int) Math.floor(rawY / TileMap.TILE_SIZE)) * TileMap.TILE_SIZE + (TileMap.TILE_SIZE / 2f)
        : rawY;

    int tileX = (int) Math.floor(x / TileMap.TILE_SIZE);
    int tileY = (int) Math.floor(y / TileMap.TILE_SIZE);
    if (tileMap.outOfBounds(tileX, tileY)) {
      return new PlacementResult.Rejected("Out of map bounds.");
    }

    if (request.requireWalkableTile()) {
      Tile tile = tileMap.tileAt(tileX, tileY);
      if (tile.blocksWalking()) {
        return new PlacementResult.Rejected("Cannot place on blocked terrain.");
      }
    }

    if (request.blockIfSolidOverlap() && definition.hasSolidCollision()) {
      CollisionProfile col = Objects.requireNonNull(definition.collisionProfile());
      Sized candidateBounds = new SimpleSizedMovable(
          mapId,
          x + col.offsetX(),
          y + col.offsetY(),
          col.width(),
          col.height()
      );
      if (overlapsSolidProp(tileMap, candidateBounds) || overlapsLivingActor(gameState, mapId, candidateBounds)) {
        return new PlacementResult.Rejected("Space is occupied.");
      }
    }

    if (request.ownerActorId() != null && request.maxActivePerOwner() > 0) {
      enforceOwnerCap(tileMap, request.ownerActorId(), definition.id(), request.maxActivePerOwner());
    }

    PropLifecycle lifecycle = request.ephemeral()
        ? PropLifecycle.temporary(request.ownerActorId(), nowMs, request.ttlMs())
        : new PropLifecycle(request.ownerActorId(), false, nowMs, null);

    Prop prop = new Prop(
        Identities.newUnique("prop-", ""),
        mapId,
        definition,
        x,
        y,
        null,
        lifecycle
    );
    tileMap.addProp(prop);
    containerInitializer.populateInitialItems(prop);
    return new PlacementResult.Placed(prop);
  }

  private void enforceOwnerCap(TileMap tileMap, String ownerId, String definitionId, int maxActive) {
    List<Prop> existing = tileMap.props().stream()
        .filter(p -> definitionId.equals(p.definition().id()))
        .filter(p -> ownerId.equals(p.ownerActorId().orElse(null)))
        .sorted(Comparator.comparing(Prop::id))
        .toList();

    int excess = (existing.size() + 1) - maxActive;
    for (int i = 0; i < excess && i < existing.size(); i++) {
      tileMap.removePropById(existing.get(i).id());
    }
  }

  private boolean overlapsSolidProp(TileMap tileMap, Sized candidateBounds) {
    for (Prop existing : tileMap.props()) {
      Optional<Sized> bounds = existing.walkingCollisionBounds();
      if (bounds.isPresent() && overlaps(candidateBounds, bounds.get())) {
        return true;
      }
    }
    return false;
  }

  private boolean overlapsLivingActor(GameState gameState, String mapId, Sized candidateBounds) {
    return gameState.actorsOnMap(mapId).stream()
        .filter(Actor::isAlive)
        .anyMatch(actor -> actor.overlaps(candidateBounds));
  }

  private static boolean overlaps(Sized a, Sized b) {
    return a.x() < b.x() + b.width()
        && a.x() + a.width() > b.x()
        && a.y() < b.y() + b.height()
        && a.y() + a.height() > b.y();
  }
}
