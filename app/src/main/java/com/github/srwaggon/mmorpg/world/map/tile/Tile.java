package com.github.srwaggon.mmorpg.world.map.tile;

import com.github.srwaggon.mmorpg.world.map.tile.warp.WarpTarget;

import jakarta.annotation.Nullable;

public record Tile(
    String spriteId,
    String foregroundSpriteId,
    boolean blocksWalking,
    boolean blocksFlying,
    WarpTarget warpTarget
) {

  public static final Tile DEFAULT_TILE = new Tile(null, null, false, false, null);

  public Tile withSpriteId(String spriteId) {
    return new Tile(spriteId, foregroundSpriteId, blocksWalking, blocksFlying, warpTarget);
  }

  public Tile withForegroundSpriteId(String foregroundSpriteId) {
    return new Tile(spriteId, foregroundSpriteId, blocksWalking, blocksFlying, warpTarget);
  }

  public Tile withBlocksWalking(boolean blocksWalking) {
    return new Tile(spriteId, foregroundSpriteId, blocksWalking, blocksFlying, warpTarget);
  }

  public Tile withBlocksFlying(boolean blocksFlying) {
    return new Tile(spriteId, foregroundSpriteId, blocksWalking, blocksFlying, warpTarget);
  }

  public Tile withWarpTarget(@Nullable WarpTarget warpTarget) {
    return new Tile(spriteId, foregroundSpriteId, blocksWalking, blocksFlying, warpTarget);
  }

}
