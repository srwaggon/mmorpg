package com.github.srwaggon.mmorpg.simulation.movement.collision;

import com.github.srwaggon.mmorpg.simulation.movement.Positioned;
import com.github.srwaggon.mmorpg.utilities.Distance;

import java.util.Objects;

public interface Sized extends Positioned {

  float width();

  float height();

  default float centerX() {
    return x() + width() / 2;
  }

  default float centerY() {
    return y() + height() / 2;
  }

  default boolean overlaps(Sized other) {
    if (!Objects.equals(this.mapId(), other.mapId())) {
      return false;
    }
    return this.x() < other.x() + other.width()
        && this.x() + this.width() > other.x()
        && this.y() < other.y() + other.height()
        && this.y() + this.height() > other.y();
  }

  default float distance(Sized sized) {
    return Distance.between(
        centerX(),
        centerY(),
        sized.centerX(),
        sized.centerY());
  }

}
