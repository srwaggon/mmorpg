package com.github.srwaggon.mmorpg.world;

import org.jspecify.annotations.NonNull;

public enum CardinalDirection {
  RIGHT(0F, 1, 0),
  DOWN((float) (Math.PI / 2.0), 0, 1),
  LEFT((float) Math.PI, -1, 0),
  UP((float) (-Math.PI / 2.0), 0, -1);

  public final float angleRadians;
  public final int stepX;
  public final int stepY;

  CardinalDirection(float angleRadians, int stepX, int stepY) {
    this.angleRadians = angleRadians;
    this.stepX = stepX;
    this.stepY = stepY;
  }

  public static @NonNull CardinalDirection directionToward(float dx, float dy) {
    if (Math.abs(dx) >= Math.abs(dy)) {
      return dx >= 0 ? RIGHT : LEFT;
    }
    return dy >= 0 ? DOWN : UP;
  }

  public CardinalDirection opposite() {
    return switch (this) {
      case UP -> DOWN;
      case DOWN -> UP;
      case LEFT -> RIGHT;
      case RIGHT -> LEFT;
    };
  }

  public static CardinalDirection fromAngle(float rawAngleRadians) {
    double normalized = Math.atan2(Math.sin(rawAngleRadians), Math.cos(rawAngleRadians));
    if (normalized >= -Math.PI / 4.0 && normalized < Math.PI / 4.0) {
      return RIGHT;
    }
    if (normalized >= Math.PI / 4.0 && normalized < 3.0 * Math.PI / 4.0) {
      return DOWN;
    }
    if (normalized >= -3.0 * Math.PI / 4.0 && normalized < -Math.PI / 4.0) {
      return UP;
    }
    return LEFT;
  }

  public static CardinalDirection fromVector(float deltaX, float deltaY, CardinalDirection fallback) {
    if (deltaX == 0f && deltaY == 0f) {
      return fallback;
    }
    return fromAngle((float) Math.atan2(deltaY, deltaX));
  }

  public boolean isHorizontal() {
    return this == LEFT ||  this == RIGHT;
  }
}
