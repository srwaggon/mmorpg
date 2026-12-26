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

  public static boolean intersectsBox(
      float originX,
      float originY,
      float aimAngle,
      float boxX,
      float boxY,
      float boxWidth,
      float boxHeight,
      float maxRange,
      float halfArcRadians
  ) {
    if (maxRange <= 0f || boxWidth <= 0f || boxHeight <= 0f) {
      return false;
    }

    float maxX = boxX + boxWidth;
    float maxY = boxY + boxHeight;

    float closestX = Math.clamp(originX, boxX, maxX);
    float closestY = Math.clamp(originY, boxY, maxY);
    float dx = closestX - originX;
    float dy = closestY - originY;
    float distSq = dx * dx + dy * dy;

    if (distSq > maxRange * maxRange) {
      return false;
    }
    if (distSq == 0f || halfArcRadians >= (float) Math.PI) {
      return true;
    }

    float dist = (float) Math.sqrt(distSq);
    float dot = (dx / dist) * (float) Math.cos(aimAngle)
        + (dy / dist) * (float) Math.sin(aimAngle);
    if (dot >= Math.cos(halfArcRadians)) {
      return true;
    }

    return rayIntersectsBox(originX, originY, aimAngle - halfArcRadians, maxRange, boxX, boxY, maxX, maxY)
        || rayIntersectsBox(originX, originY, aimAngle + halfArcRadians, maxRange, boxX, boxY, maxX, maxY);
  }

  private static boolean rayIntersectsBox(
      float originX,
      float originY,
      float angle,
      float maxRange,
      float minX,
      float minY,
      float maxX,
      float maxY
  ) {
    float dirX = (float) Math.cos(angle);
    float dirY = (float) Math.sin(angle);

    float tMin = 0f;
    float tMax = maxRange;

    if (Math.abs(dirX) < 1e-6f) {
      if (originX < minX || originX > maxX) {
        return false;
      }
    } else {
      float invX = 1f / dirX;
      float t1 = (minX - originX) * invX;
      float t2 = (maxX - originX) * invX;
      tMin = Math.max(tMin, Math.min(t1, t2));
      tMax = Math.min(tMax, Math.max(t1, t2));
      if (tMin > tMax) {
        return false;
      }
    }

    if (Math.abs(dirY) < 1e-6f) {
      return originY >= minY && originY <= maxY;
    } else {
      float invY = 1f / dirY;
      float t1 = (minY - originY) * invY;
      float t2 = (maxY - originY) * invY;
      tMin = Math.max(tMin, Math.min(t1, t2));
      tMax = Math.min(tMax, Math.max(t1, t2));
      return tMin <= tMax;
    }
  }
}
