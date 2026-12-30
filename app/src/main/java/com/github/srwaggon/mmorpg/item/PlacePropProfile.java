package com.github.srwaggon.mmorpg.item;

import com.github.srwaggon.mmorpg.world.prop.PropPlacementService.PlacementRequest;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record PlacePropProfile(
    String propDefinitionId,
    float placementDistancePixels,
    boolean ephemeral,
    @Nullable Long ttlMs,
    int maxActivePerOwner,
    boolean snapToTileCenter,
    boolean requireWalkableTile,
    boolean blockIfSolidOverlap
) {
  public PlacePropProfile {
    Objects.requireNonNull(propDefinitionId, "propDefinitionId must not be null");
    if (placementDistancePixels <= 0) {
      placementDistancePixels = 28f;
    }
  }

  public PlacementRequest toRequest(@Nullable String ownerActorId) {
    return new PlacementRequest(
        propDefinitionId,
        ownerActorId,
        ephemeral,
        ttlMs,
        maxActivePerOwner,
        snapToTileCenter,
        requireWalkableTile,
        blockIfSolidOverlap
    );
  }
}
