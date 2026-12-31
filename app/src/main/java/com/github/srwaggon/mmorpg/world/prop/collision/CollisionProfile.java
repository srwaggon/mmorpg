package com.github.srwaggon.mmorpg.world.prop.collision;

public record CollisionProfile(
    float offsetX,
    float offsetY,
    float width,
    float height,
    boolean blocksWalking,
    boolean blocksProjectiles
) {
  public CollisionProfile {
    if (width <= 0f || height <= 0f) {
      throw new IllegalArgumentException("Collision dimensions must be positive");
    }
  }

  public static CollisionProfile solidBox(float offsetX, float offsetY, float width, float height) {
    return new CollisionProfile(offsetX, offsetY, width, height, true, true);
  }

  public static CollisionProfile walkingObstacle(float offsetX, float offsetY, float width, float height) {
    return new CollisionProfile(offsetX, offsetY, width, height, true, false);
  }
}
