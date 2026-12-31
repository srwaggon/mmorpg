package com.github.srwaggon.mmorpg.world.map.tile.warp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;

import jakarta.annotation.Nullable;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record WarpTarget(
    @Nullable String targetMapId,
    @Nullable WorldCoordinate worldCoordinate,
    int targetTileX,
    int targetTileY
) {
  public WarpTarget(String targetMapId, int targetTileX, int targetTileY) {
    this(targetMapId, null, targetTileX, targetTileY);
  }

  public WarpTarget(WorldCoordinate worldCoordinate, int targetTileX, int targetTileY) {
    this(null, worldCoordinate, targetTileX, targetTileY);
  }

  public boolean isEmpty() {
    boolean hasMapId = targetMapId != null && !targetMapId.isBlank();
    boolean hasCoordinate = worldCoordinate != null
        && worldCoordinate.worldId() != null
        && !worldCoordinate.worldId().isBlank();
    return !hasMapId && !hasCoordinate;
  }
}
