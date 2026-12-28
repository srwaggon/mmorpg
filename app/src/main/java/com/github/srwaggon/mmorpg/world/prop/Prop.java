package com.github.srwaggon.mmorpg.world.prop;

import com.github.srwaggon.mmorpg.simulation.movement.collision.SimpleSizedMovable;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Sized;
import com.github.srwaggon.mmorpg.world.prop.profile.CollisionProfile;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class Prop {

  private final String id;
  private final String mapId;
  private final PropDefinition definition;
  private final float x;
  private final float y;
  private final @Nullable String customText;
  private boolean active = true;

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
  }

  public String id() { return id; }
  public String mapId() { return mapId; }
  public PropDefinition definition() { return definition; }
  public float x() { return x; }
  public float y() { return y; }
  public Optional<String> customText() { return Optional.ofNullable(customText); }
  public boolean isActive() { return active; }

  public void setActive(boolean active) {
    this.active = active;
  }

  public boolean blocksWalking() {
    return active && definition.hasSolidCollision();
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

  public Optional<Sized> projectileCollisionBounds() {
    if (!blocksProjectiles()) {
      return Optional.empty();
    }
    return Optional.of(computeCollisionBounds());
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

  public String activeSpriteId() {
    return definition().spriteId();
  }
}
