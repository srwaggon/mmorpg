package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.persistence.Identifiable;

public class TileTemplate implements Identifiable<String> {

  private String id;
  private char symbol;
  private String spriteId;
  private boolean isWalkable;
  private boolean isFlyable;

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

  public boolean isWalkable() {
    return isWalkable;
  }

  public void setWalkable(boolean walkable) {
    this.isWalkable = walkable;
  }

  public boolean isFlyable() {
    return isFlyable;
  }

  public void setFlyable(boolean flyable) {
    this.isFlyable = flyable;
  }

  public Tile toTile() {
    return new Tile(spriteId, null, isWalkable, isFlyable);
  }
}
