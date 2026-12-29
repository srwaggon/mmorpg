package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.PropDefinition;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public class TileMap {
  public static final int TILE_SIZE = 32;

  public final String id;
  private int widthTiles;
  private int heightTiles;
  private Tile[][] tiles;
  private WorldCoordinate worldCoordinate;
  private final Map<CardinalDirection, String> neighbors = new EnumMap<>(CardinalDirection.class);
  private long lastPlayerActivityMs = System.currentTimeMillis();
  private final List<ActorSpawn> spawns = new ArrayList<>();
  private final List<Prop> props = new ArrayList<>();

  public TileMap(String id, Tile[][] tiles) {
    this.id = id;
    this.heightTiles = tiles.length;
    this.widthTiles = tiles.length > 0 ? tiles[0].length : 0;
    this.tiles = tiles;
  }

  public String id() {
    return id;
  }

  @NonNull
  public Set<Tile> getTilesWithin(float x, float y, float width, float height) {
    float right = x + width - 0.01f;
    float bottom = y + height - 0.01f;

    int minTileX = (int) Math.floor(x / TILE_SIZE);
    int maxTileX = (int) Math.floor(right / TILE_SIZE);
    int minTileY = (int) Math.floor(y / TILE_SIZE);
    int maxTileY = (int) Math.floor(bottom / TILE_SIZE);

    return getTiles(minTileY, maxTileY, minTileX, maxTileX);
  }

  @NonNull
  public Set<Tile> getTiles(int minTileY, int maxTileY, int minTileX, int maxTileX) {
    Set<Tile> tiles = new HashSet<>();
    for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
      for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
        if (withinBounds(tileX, tileY)) {
          tiles.add(tileAt(tileX, tileY));
        }
      }
    }
    return tiles;
  }

  public Tile[][] tiles() {
    return tiles;
  }

  public Tile tileAt(int tileX, int tileY) {
    return tiles[tileY][tileX];
  }

  public void setTile(int tileX, int tileY, Tile tile) {
    tiles[tileY][tileX] = tile;
  }

  public int getWidthTiles() {
    return widthTiles;
  }

  public int getHeightTiles() {
    return heightTiles;
  }

  public float widthPixels() {return widthTiles * TILE_SIZE;}

  public float heightPixels() {return heightTiles * TILE_SIZE;}

  public Optional<String> neighbor(CardinalDirection direction) {
    return Optional.ofNullable(neighbors.get(direction));
  }

  public void connectNeighbor(CardinalDirection direction, String neighborId) {
    neighbors.put(direction, neighborId);
  }

  public Map<CardinalDirection, String> neighbors() {
    return neighbors;
  }

  public boolean isSolidAtTile(int tileX, int tileY) {
    return withinBounds(tileX, tileY) && !tiles[tileY][tileX].blocksWalking();
  }

  public boolean hasProperty(int tileX, int tileY, Predicate<Tile> property) {
    return withinBounds(tileX, tileY) && property.test(tileAt(tileX, tileY));
  }

  public boolean outOfBounds(int tileX, int tileY) {
    return !withinBounds(tileX, tileY);
  }

  public boolean withinBounds(int tileX, int tileY) {
    return 0 <= tileX && tileX < widthTiles && 0 <= tileY && tileY < heightTiles;
  }

  public void resize(int newWidthTiles, int newHeightTiles) {
    if (newWidthTiles < 5 || newHeightTiles < 5) {
      throw new IllegalArgumentException("Map dimensions must be at least 5x5 tiles.");
    }

    Tile[][] resizedGrid = new Tile[newHeightTiles][newWidthTiles];

    for (int row = 0; row < newHeightTiles; row++) {
      for (int column = 0; column < newWidthTiles; column++) {
        resizedGrid[row][column] = row < this.heightTiles && column < this.widthTiles
            ? tiles[row][column]
            : Tile.DEFAULT_TILE;
      }
    }

    this.tiles = resizedGrid;
    this.widthTiles = newWidthTiles;
    this.heightTiles = newHeightTiles;
  }

  public Optional<WorldCoordinate> getWorldCoordinate() {
    return Optional.ofNullable(worldCoordinate);
  }

  public void setWorldCoordinate(WorldCoordinate worldCoordinate) {
    this.worldCoordinate = worldCoordinate;
  }

  public long getLastPlayerActivityMs() {
    return lastPlayerActivityMs;
  }

  public void markPlayerActivity(long nowMs) {
    this.lastPlayerActivityMs = nowMs;
  }

  public List<ActorSpawn> spawns() {
    return List.copyOf(spawns);
  }

  public void setSpawns(List<ActorSpawn> initialSpawns) {
    spawns.clear();
    if (initialSpawns != null) {
      spawns.addAll(initialSpawns);
    }
  }

  public List<ActorSpawn> removeSpawnsAt(int tileX, int tileY) {
    List<ActorSpawn> removed = spawns.stream()
        .filter(spawn -> spawn.isAtTile(tileX, tileY))
        .toList();
    spawns.removeIf(spawn -> spawn.isAtTile(tileX, tileY));
    return removed;
  }

  public List<ActorSpawn> replaceSpawnAt(ActorSpawn newSpawn) {
    List<ActorSpawn> replaced = removeSpawnsAt(newSpawn.tileX(), newSpawn.tileY());
    spawns.add(newSpawn);
    return replaced;
  }

  public List<Prop> props() {
    return List.copyOf(props);
  }

  public void setProps(List<Prop> props) {
    this.props.clear();
    if (props != null) {
      this.props.addAll(props);
    }
  }

  public void addProp(Prop prop) {
    props.add(Objects.requireNonNull(prop));
  }

  public Optional<Prop> findPropById(String objectId) {
    return props.stream()
        .filter(object -> object.id().equals(objectId))
        .findFirst();
  }

  public boolean removePropById(String objectId) {
    return props.removeIf(object -> object.id().equals(objectId));
  }

  public void refreshPropsForDefinition(PropDefinition updatedDefinition) {
    if (updatedDefinition == null) {
      return;
    }
    for (Prop prop : props) {
      if (prop.definition().id().equals(updatedDefinition.id())) {
        prop.refreshDefinition(updatedDefinition);
      }
    }
  }

}
