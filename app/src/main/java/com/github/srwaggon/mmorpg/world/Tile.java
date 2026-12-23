package com.github.srwaggon.mmorpg.world;

public record Tile(
    TileType type,
    String spriteId,
    WarpTarget warpTarget,
    boolean isWalkable,
    boolean isFlyable
) {
  public record WarpTarget(String targetMapId, int targetTileX, int targetTileY) {}

  public static Tile dirt() {
    return new Tile(TileType.FLOOR, "dirt", null, true, true);
  }

  public static Tile grass() {
    return new Tile(TileType.FLOOR, "grass", null, true, true);
  }

  public static Tile stone() {
    return new Tile(TileType.WALL, "stone", null, false, true);
  }

  public static Tile water() {
    return new Tile(TileType.WALL, "water", null, false, true);
  }

  public boolean isUnwalkable() {
    return !isWalkable;
  }

  public boolean isUnflyable() {
    return !isFlyable;
  }

  public static Tile ofSymbol(char symbol) {
    return switch (symbol) {
      case '#' -> stone();
      default -> grass();
    };
  }

  public char toSymbol() {
    return (type == TileType.WALL) ? '#' : '.';
  }
}
