package com.github.srwaggon.mmorpg.prop;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.srwaggon.mmorpg.world.SpriteAnchor;
import com.github.srwaggon.mmorpg.prop.collision.CollisionProfile;
import com.github.srwaggon.mmorpg.prop.container.ContainerProfile;
import com.github.srwaggon.mmorpg.prop.destruct.DestructibleProfile;
import com.github.srwaggon.mmorpg.prop.door.DoorProfile;
import com.github.srwaggon.mmorpg.prop.harvest.HarvestableProfile;
import com.github.srwaggon.mmorpg.prop.interaction.InteractionProfile;
import com.github.srwaggon.mmorpg.prop.lock.LockProfile;
import com.github.srwaggon.mmorpg.prop.shrine.ShrineProfile;
import com.github.srwaggon.mmorpg.prop.sign.SignProfile;
import com.github.srwaggon.mmorpg.prop.station.StationProfile;
import com.github.srwaggon.mmorpg.prop.trigger.TriggerProfile;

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
