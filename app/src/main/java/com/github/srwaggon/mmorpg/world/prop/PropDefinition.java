package com.github.srwaggon.mmorpg.world.prop;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.srwaggon.mmorpg.world.SpriteAnchor;
import com.github.srwaggon.mmorpg.world.prop.profile.CollisionProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.ContainerProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.DestructibleProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.DoorProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.HarvestableProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.InteractionProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.LockProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.ShrineProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.SignProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.StationProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.TriggerProfile;

import org.jetbrains.annotations.Nullable;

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
    @Nullable DestructibleProfile destructibleProfile,
    @Nullable ContainerProfile containerProfile,
    @Nullable StationProfile stationProfile,
    @Nullable DoorProfile doorProfile,
    @Nullable ShrineProfile shrineProfile,
    @Nullable TriggerProfile triggerProfile,
    @Nullable LockProfile lockProfile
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

  @JsonIgnore
  public boolean isInteractable() {
    return interactionProfile != null;
  }
}
