package com.github.srwaggon.mmorpg.simulation.combat;

public class ConeGeometry {
  private ConeGeometry() {
  }

  public static boolean isWithinCone(
      float originX,
      float originY,
      float aimAngle,
      float targetX,
      float targetY,
      float maxRange,
      float halfArcRadians
  ) {
    float dx = targetX - originX;
    float dy = targetY - originY;
    float dist = (float) Math.hypot(dx, dy);
    if (dist > maxRange || dist == 0f) {
      return false;
    }

    float dot = (dx / dist) * (float) Math.cos(aimAngle)
        + (dy / dist) * (float) Math.sin(aimAngle);
    return dot >= Math.cos(halfArcRadians);
  }
}
