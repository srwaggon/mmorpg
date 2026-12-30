package com.github.srwaggon.mmorpg.simulation.combat.net;

import com.github.srwaggon.mmorpg.simulation.combat.Projectile;
import com.github.srwaggon.mmorpg.world.CardinalDirection;

public record ProjectileStatePacket(
    String id,
    String spriteId,
    int renderWidth,
    int renderHeight,
    CardinalDirection facing,
    int x,
    int y,
    int width,
    int height
) {
  public static ProjectileStatePacket from(Projectile projectile) {
    return new ProjectileStatePacket(
        projectile.id,
        projectile.spriteId,
        Math.round(projectile.renderWidth),
        Math.round(projectile.renderHeight),
        projectile.facing,
        Math.round(projectile.x),
        Math.round(projectile.y),
        Math.round(projectile.width),
        Math.round(projectile.height)
    );
  }
}
