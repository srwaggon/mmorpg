package com.github.srwaggon.mmorpg.world;

public record Tile(
    String spriteId,
    WarpTarget warpTarget,
    boolean isWalkable,
    boolean isFlyable
) {

  public static final Tile DEFAULT_TILE = new Tile(null, null, true, true);

  public boolean isUnwalkable() {
    return !isWalkable;
  }

  public boolean isUnflyable() {
    return !isFlyable;
  }

}
