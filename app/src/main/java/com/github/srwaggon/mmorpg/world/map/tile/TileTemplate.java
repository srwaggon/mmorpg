package com.github.srwaggon.mmorpg.world.map.tile;

public record TileTemplate(
    String id,
    char symbol,
    String spriteId,
    String foregroundSpriteId,
    boolean blocksWalking,
    boolean blocksFlying
) {
  public Tile toTile() {
    return new Tile(spriteId, foregroundSpriteId, blocksWalking, blocksFlying, null);
  }
}
