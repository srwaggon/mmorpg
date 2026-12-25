package com.github.srwaggon.mmorpg.world.map.tile;

import com.github.srwaggon.mmorpg.world.WarpTarget;

import jakarta.annotation.Nullable;

public record Tile(
    String spriteId,
    WarpTarget warpTarget,
    boolean blocksWalking,
    boolean blocksFlying
) {

  public static final Tile DEFAULT_TILE = new Tile(null, null, false, false);

  public Tile withWarpTarget(@Nullable WarpTarget warpTarget) {
    return new Tile(spriteId, warpTarget, blocksWalking, blocksFlying);
  }

  public Tile withBlocksWalking(boolean blocksWalking) {
    return new Tile(spriteId, warpTarget, blocksWalking, blocksFlying);
  }

  public Tile withBlocksFlying(boolean blocksFlying) {
    return new Tile(spriteId, warpTarget, blocksWalking, blocksFlying);
  }

  public Tile withSpriteId(String spriteId) {
    return new Tile(spriteId, warpTarget, blocksWalking, blocksFlying);
  }

}
