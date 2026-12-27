package com.github.srwaggon.mmorpg.item.equipment;

import org.jetbrains.annotations.Nullable;

public record ProjectileProfile(
    String spriteId,
    float speed,
    float width,
    float height,
    float renderWidth,
    float renderHeight,
    @Nullable AmmunitionType requiredAmmunitionType
) {
  public ProjectileProfile {
    if (spriteId == null || spriteId.isBlank()) {
      spriteId = "arrow";
    }
    if (speed <= 0f) {
      speed = 420f;
    }
    if (width <= 0f) {
      width = 4f;
    }
    if (height <= 0f) {
      height = 4f;
    }
    if (renderWidth <= 0f) {
      renderWidth = 32f;
    }
    if (renderHeight <= 0f) {
      renderHeight = 32f;
    }
  }
}
