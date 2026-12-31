package com.github.srwaggon.mmorpg.simulation.movement.collision;

import com.github.srwaggon.mmorpg.world.entity.Sized;

import java.util.Objects;

public final class SimpleSizedMovable implements SizedMovable {
  private String mapId;
  private float x;
  private float y;
  private float width;
  private float height;

  public SimpleSizedMovable(
      String mapId,
      float x,
      float y,
      float width,
      float height
  ) {
    this.mapId = mapId;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
  }

  public static SimpleSizedMovable from(Sized sized) {
    return new SimpleSizedMovable(
        sized.mapId(),
        sized.x(),
        sized.y(),
        sized.width(),
        sized.height()
    );
  }

  @Override
  public void moveTo(String mapId, float x, float y) {
    this.mapId = mapId;
    this.x = x;
    this.y = y;
  }

  @Override
  public String mapId() {return mapId;}

  @Override
  public float x() {return x;}

  @Override
  public float y() {return y;}

  @Override
  public float width() {return width;}

  @Override
  public float height() {return height;}

  @Override
  public boolean equals(Object obj) {
    if (obj == this) {
      return true;
    }
    if (obj == null || obj.getClass() != this.getClass()) {
      return false;
    }
    var that = (SimpleSizedMovable) obj;
    return Objects.equals(this.mapId, that.mapId) &&
        Float.floatToIntBits(this.x) == Float.floatToIntBits(that.x) &&
        Float.floatToIntBits(this.y) == Float.floatToIntBits(that.y) &&
        Float.floatToIntBits(this.width) == Float.floatToIntBits(that.width) &&
        Float.floatToIntBits(this.height) == Float.floatToIntBits(that.height);
  }

  @Override
  public int hashCode() {
    return Objects.hash(mapId, x, y, width, height);
  }

  @Override
  public String toString() {
    return "SimpleSized[" +
        "mapId=" + mapId + ", " +
        "x=" + x + ", " +
        "y=" + y + ", " +
        "width=" + width + ", " +
        "height=" + height + ']';
  }

}
