package com.github.srwaggon.mmorpg.world.prop;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.srwaggon.mmorpg.world.SpriteAnchor;
import com.github.srwaggon.mmorpg.world.prop.collision.CollisionProfile;
import com.github.srwaggon.mmorpg.world.prop.container.ContainerProfile;
import com.github.srwaggon.mmorpg.world.prop.destruct.DestructibleProfile;
import com.github.srwaggon.mmorpg.world.prop.door.DoorProfile;
import com.github.srwaggon.mmorpg.world.prop.harvest.HarvestableProfile;
import com.github.srwaggon.mmorpg.world.prop.interaction.InteractionProfile;
import com.github.srwaggon.mmorpg.world.prop.lock.LockProfile;
import com.github.srwaggon.mmorpg.world.prop.shrine.ShrineProfile;
import com.github.srwaggon.mmorpg.world.prop.sign.SignProfile;
import com.github.srwaggon.mmorpg.world.prop.station.StationProfile;
import com.github.srwaggon.mmorpg.world.prop.trigger.TriggerProfile;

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
