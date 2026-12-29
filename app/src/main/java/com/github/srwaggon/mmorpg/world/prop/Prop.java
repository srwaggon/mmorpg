package com.github.srwaggon.mmorpg.world.prop;

import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SimpleSizedMovable;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Sized;
import com.github.srwaggon.mmorpg.world.prop.profile.CollisionProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.DepletionMode;
import com.github.srwaggon.mmorpg.world.prop.profile.DepletionProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.DestructibleProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.HarvestableProfile;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class Prop {

  private final String id;
  private final String mapId;
  private PropDefinition definition;
  private final float x;
  private final float y;
  private final @Nullable String customText;
  private boolean active = true;
  private boolean depleted = false;
  private @Nullable DepletionProfile activeDepletionProfile;
  private @Nullable Long respawnAtEpochMs;
  private int remainingCharges;
  private int currentHitPoints;
  private @Nullable Inventory containerInventory;

  public Prop(
      String id,
      String mapId,
      PropDefinition definition,
      float x,
      float y,
      @Nullable String customText
  ) {
    this.id = Objects.requireNonNull(id, "id must not be null");
    this.mapId = Objects.requireNonNull(mapId, "mapId must not be null");
    this.definition = Objects.requireNonNull(definition, "definition must not be null");
    this.x = x;
    this.y = y;
    this.customText = customText;
    resetCapabilities();
    containerInventory = definition.containerProfile() != null ? new Inventory(definition.containerProfile().capacity()) : null;
  }

  private void resetCapabilities() {
    HarvestableProfile harvestable = definition.harvestableProfile();
    this.remainingCharges = harvestable != null ? harvestable.maxCharges() : 0;

    DestructibleProfile destructible = definition.destructibleProfile();
    this.currentHitPoints = destructible != null ? destructible.maxHitPoints() : 0;
  }

  public String id() { return id; }
  public String mapId() { return mapId; }
  public PropDefinition definition() { return definition; }
  public float x() { return x; }
  public float y() { return y; }
  public Optional<String> customText() { return Optional.ofNullable(customText); }
  public boolean isActive() { return active; }
  public boolean isDepleted() { return depleted; }

  public void setActive(boolean active) {
    this.active = active;
  }

  public boolean isVisible() {
    if (active) {
      return true;
    }
    return depleted
        && activeDepletionProfile != null
        && activeDepletionProfile.mode() == DepletionMode.SWITCH_SPRITE;
  }

  public String activeSpriteId() {
    if (depleted
        && activeDepletionProfile != null
        && activeDepletionProfile.mode() == DepletionMode.SWITCH_SPRITE
        && activeDepletionProfile.depletedSpriteId() != null) {
      return activeDepletionProfile.depletedSpriteId();
    }
    return definition.spriteId();
  }

  public boolean blocksWalking() {
    if (!definition.hasSolidCollision()) {
      return false;
    }
    if (active) {
      return true;
    }
    return depleted
        && activeDepletionProfile != null
        && activeDepletionProfile.mode() == DepletionMode.SWITCH_SPRITE
        && activeDepletionProfile.blocksWalkingWhenDepleted();
  }

  public boolean blocksProjectiles() {
    CollisionProfile profile = definition.collisionProfile();
    return active && profile != null && profile.blocksProjectiles();
  }

  public Optional<Sized> walkingCollisionBounds() {
    if (!blocksWalking()) {
      return Optional.empty();
    }
    return Optional.of(computeCollisionBounds());
  }

  public Optional<Sized> activeWalkingCollisionBounds() {
    if (!definition.hasSolidCollision()) {
      return Optional.empty();
    }
    return Optional.of(computeCollisionBounds());
  }

  public Optional<Sized> projectileCollisionBounds() {
    if (!blocksProjectiles()) {
      return Optional.empty();
    }
    return Optional.of(computeCollisionBounds());
  }

  public void consumeCharge(DepletionProfile depletionProfile, long nowMs) {
    if (remainingCharges > 0) {
      remainingCharges -= 1;
    }
    if (remainingCharges <= 0) {
      deplete(depletionProfile, nowMs);
    }
  }

  public boolean applyDamage(int damage, DepletionProfile depletionProfile, long nowMs) {
    currentHitPoints = Math.max(0, currentHitPoints - Math.max(0, damage));
    if (currentHitPoints <= 0) {
      deplete(depletionProfile, nowMs);
      return true;
    }
    return false;
  }

  public void deplete(DepletionProfile depletionProfile, long nowMs) {
    this.active = false;
    this.depleted = true;
    this.activeDepletionProfile = depletionProfile;
    this.respawnAtEpochMs = depletionProfile.canRespawn()
        ? nowMs + depletionProfile.respawnDurationMs()
        : null;
  }

  public boolean isReadyToRespawn(long nowMs) {
    return depleted && respawnAtEpochMs != null && nowMs >= respawnAtEpochMs;
  }

  public void restore() {
    this.active = true;
    this.depleted = false;
    this.activeDepletionProfile = null;
    this.respawnAtEpochMs = null;
    resetCapabilities();
  }

  private Sized computeCollisionBounds() {
    CollisionProfile profile = Objects.requireNonNull(definition.collisionProfile());
    return new SimpleSizedMovable(
        mapId,
        x + profile.offsetX(),
        y + profile.offsetY(),
        profile.width(),
        profile.height()
    );
  }

  public PropPlacement toPlacement() {
    return new PropPlacement(id, definition.id(), x, y, customText);
  }

  public Optional<Inventory> containerInventory() {
    return Optional.ofNullable(containerInventory);
  }

  public void refreshDefinition(PropDefinition updatedDefinition) {
    if (updatedDefinition == null || !updatedDefinition.id().equals(this.definition.id())) {
      return;
    }
    this.definition = updatedDefinition;
    restore();

    if (updatedDefinition.containerProfile() != null) {
      int newCapacity = updatedDefinition.containerProfile().capacity();
      if (this.containerInventory == null || this.containerInventory.capacity() != newCapacity) {
        this.containerInventory = new Inventory(newCapacity);
      }
    } else {
      this.containerInventory = null;
    }
  }
}
