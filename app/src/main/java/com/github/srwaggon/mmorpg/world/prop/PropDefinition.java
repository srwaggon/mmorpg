package com.github.srwaggon.mmorpg.world.prop;

import com.github.srwaggon.mmorpg.world.SpriteAnchor;
import com.github.srwaggon.mmorpg.world.prop.profile.CollisionProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.DestructibleProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.HarvestableProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.InteractionProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.SignProfile;

import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record PropDefinition(
    String id,
    String displayName,
    String spriteId,
    int renderWidth,
    int renderHeight,
    SpriteAnchor anchor,
    @Nullable CollisionProfile collisionProfile,
    @Nullable InteractionProfile interactionProfile,
    @Nullable SignProfile signProfile,
    @Nullable HarvestableProfile harvestableProfile,
    @Nullable DestructibleProfile destructibleProfile
    ) {
  public PropDefinition {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(displayName, "displayName must not be null");
    Objects.requireNonNull(spriteId, "spriteId must not be null");
    if (renderWidth <= 0 || renderHeight <= 0) {
      throw new IllegalArgumentException("renderWidth and renderHeight must be positive");
    }
    anchor = anchor != null ? anchor : SpriteAnchor.BOTTOM_CENTER;
  }

  public boolean hasSolidCollision() {
    return collisionProfile != null && collisionProfile.blocksWalking();
  }

  public boolean isInteractable() {
    return interactionProfile != null;
  }
}
