package com.github.srwaggon.mmorpg.world.map.tile;

import com.github.srwaggon.mmorpg.persistence.Identifiable;

public class TileTemplate implements Identifiable<String> {

  private String id;
  private char symbol;
  private String spriteId;
  private String foregroundSpriteId;
  private boolean blocksWalking;
  private boolean blocksFlying;

  @Override
  public String getId() {
    return id;
  }

  @Override
  public void setId(String id) {
    this.id = id;
  }

  public TileTemplate withId(String id) {
    this.id = id;
    return this;
  }

  public char getSymbol() {
    return symbol;
  }

  public TileTemplate withSymbol(char symbol) {
    this.symbol = symbol;
    return this;
  }

  public String getSpriteId() {
    return spriteId;
  }

  public TileTemplate withSpriteId(String spriteId) {
    this.spriteId = spriteId;
    return this;
  }

  public boolean isBlocksWalking() {
    return blocksWalking;
  }

  public void setBlocksWalking(boolean blocksWalking) {
    this.blocksWalking = blocksWalking;
  }

  public boolean isBlocksFlying() {
    return blocksFlying;
  }

  public void setBlocksFlying(boolean blocksFlying) {
    this.blocksFlying = blocksFlying;
  }

  public Tile toTile() {
    return new Tile(spriteId, foregroundSpriteId, blocksWalking, blocksFlying, null);
  }
}
