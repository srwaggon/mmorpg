package com.github.srwaggon.mmorpg.simulation;

import java.util.Objects;

public interface Collidable {
  String mapId();

  float x();

  float y();

  float width();

  float height();

  default float centerX() {
    return x() + width() / 2;
  }

  default float centerY() {
    return y() + height() / 2;
  }

  default boolean overlaps(Collidable other) {
    if (!Objects.equals(this.mapId(), other.mapId())) {
      return false;
    }
    return this.x() < other.x() + other.width()
        && this.x() + this.width() > other.x()
        && this.y() < other.y() + other.height()
        && this.y() + this.height() > other.y();
  }

  record SimpleCollidable(
      String mapId,
      float x,
      float y,
      float width,
      float height
  ) implements Collidable {
    public static SimpleCollidable from(Collidable collidable) {
      return new SimpleCollidable(
          collidable.mapId(),
          collidable.x(),
          collidable.y(),
          collidable.width(),
          collidable.height()
      );
    }
  }
}
