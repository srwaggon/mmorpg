package com.github.srwaggon.mmorpg.world;

public record Tile(
    TileType type,
    String spriteId,
    WarpTarget warpTarget
) {
  public record WarpTarget(String targetMapId, int targetTileX, int targetTileY) {}

  public static Tile dirt() {
    return new Tile(TileType.FLOOR, "dirt", null);
  }

  public static Tile grass() {
    return new Tile(TileType.FLOOR, "grass", null);
  }

  public static Tile stone() {
    return new Tile(TileType.WALL, "stone", null);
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

  public boolean isSolid() {
    return type.isSolid();
  }
}
