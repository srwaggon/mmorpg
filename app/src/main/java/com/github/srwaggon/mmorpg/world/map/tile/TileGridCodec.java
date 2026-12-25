package com.github.srwaggon.mmorpg.world.map.tile;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Nullable;

public final class TileGridCodec {

  private TileGridCodec() {}

  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record TileDefinition(
      @Nullable String spriteId,
      @Nullable String foregroundSpriteId,
      @Nullable Boolean blocksWalking,
      @Nullable Boolean blocksFlying
  ) {
    public static TileDefinition from(Tile tile) {
      return new TileDefinition(
          tile.spriteId(),
          tile.foregroundSpriteId(),
          tile.blocksWalking() ? Boolean.TRUE : null,
          tile.blocksFlying() ? Boolean.TRUE : null
      );
    }

    public Tile toTile() {
      return new Tile(
          spriteId,
          foregroundSpriteId,
          Boolean.TRUE.equals(blocksWalking),
          Boolean.TRUE.equals(blocksFlying),
          null
          );
    }
  }

  public record EncodedTileGrid(
      Map<String, TileDefinition> legend,
      List<List<String>> grid
  ) {}

  public static EncodedTileGrid encode(Tile[][] tiles) {
    Map<TileDefinition, String> keyByDefinition = new LinkedHashMap<>();
    Map<String, TileDefinition> legend = new LinkedHashMap<>();
    List<List<String>> grid = new ArrayList<>(tiles.length);

    for (Tile[] tileRow : tiles) {
      List<String> encodedRow = new ArrayList<>(tileRow.length);
      for (Tile tile : tileRow) {
        TileDefinition definition = TileDefinition.from(tile);
        String key = keyByDefinition.computeIfAbsent(definition, ignored -> {
          String nextKey = String.valueOf(legend.size());
          legend.put(nextKey, definition);
          return nextKey;
        });
        encodedRow.add(key);
      }
      grid.add(encodedRow);
    }

    return new EncodedTileGrid(legend, grid);
  }

  public static Tile[][] decode(Map<String, TileDefinition> legend, List<List<String>> grid) {
    int heightTiles = grid.size();
    int widthTiles = heightTiles > 0 ? grid.getFirst().size() : 0;
    Tile[][] tiles = new Tile[heightTiles][widthTiles];

    for (int row = 0; row < heightTiles; row++) {
      List<String> encodedRow = grid.get(row);
      for (int column = 0; column < widthTiles; column++) {
        String key = column < encodedRow.size() ? encodedRow.get(column) : null;
        TileDefinition definition = key != null ? legend.get(key) : null;
        tiles[row][column] = definition != null ? definition.toTile() : Tile.DEFAULT_TILE;
      }
    }

    return tiles;
  }
}
