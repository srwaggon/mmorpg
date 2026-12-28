package com.github.srwaggon.mmorpg.world.prop;

import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record PropPlacement(
    String id,
    String definitionId,
    float x,
    float y,
    @Nullable String customText
) {
  public PropPlacement {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(definitionId, "definitionId must not be null");
  }

  public PropPlacement(String id, String definitionId, float x, float y) {
    this(id, definitionId, x, y, null);
  }
}
