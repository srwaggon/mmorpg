package com.github.srwaggon.mmorpg.utilities;

public class Distance {
  public static float between(float x0, float y0, float x1, float y1) {
    return (float) Math.hypot(x0 - x1, y0 - y1);
  }

  public static float between(float dx, float dy) {
    return (float) Math.hypot(dx, dy);
  }
}
