package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.persistence.Identifiable;

public class TileTemplate implements Identifiable<String> {

  private String id;
  private char symbol;
  private TileType type;
  private String spriteId;
  private boolean isWalkable;
  private boolean isFlyable;

  public TileTemplate() {}

  public TileTemplate(
      String id,
      char symbol,
      TileType type,
      String spriteId,
      boolean isWalkable,
      boolean isFlyable
  ) {
    this.id = id;
    this.symbol = symbol;
    this.type = type;
    this.spriteId = spriteId;
    this.isWalkable = isWalkable;
    this.isFlyable = isFlyable;
  }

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

  public TileType getType() {
    return type;
  }

  public TileTemplate withType(TileType type) {
    this.type = type;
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
    return new Tile(type, spriteId, null, isWalkable, isFlyable);
  }
}
