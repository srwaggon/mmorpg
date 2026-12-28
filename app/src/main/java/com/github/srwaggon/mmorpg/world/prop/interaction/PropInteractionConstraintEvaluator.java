package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SimpleSizedMovable;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Sized;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.profile.InteractionProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.InteractionRangeMode;

public class PropInteractionConstraintEvaluator {

  public boolean canInteract(Actor actor, Prop prop) {
    InteractionProfile profile = prop.definition().interactionProfile();
    if (!prop.isActive() || profile == null || !actor.isAlive()) {
      return false;
    }

    Sized targetBounds = resolveInteractionBounds(prop);
    if (!satisfiesRange(actor, targetBounds, profile)) {
      return false;
    }

    return !profile.requireFacing() || isFacingBounds(actor, targetBounds);
  }

  public Sized resolveInteractionBounds(Prop prop) {
    return prop.walkingCollisionBounds()
        .orElseGet(() -> new SimpleSizedMovable(prop.mapId(), prop.x() - 8f, prop.y() - 8f, 16f, 16f));
  }

  public float distanceToBounds(Actor actor, Prop prop) {
    return edgeDistanceBetween(actor, resolveInteractionBounds(prop));
  }

  private boolean satisfiesRange(Actor actor, Sized targetBounds, InteractionProfile profile) {
    if (profile.rangeMode() == InteractionRangeMode.UNRESTRICTED) {
      return true;
    }

    float distance = edgeDistanceBetween(actor, targetBounds);
    if (profile.rangeMode() == InteractionRangeMode.CUSTOM_RANGE) {
      return distance >= profile.minRange() && distance <= profile.maxRange();
    }

    float effectiveReach = actor.getInteractionReach() + profile.extraReachMargin();
    return distance <= effectiveReach;
  }

  private float edgeDistanceBetween(Sized first, Sized second) {
    float dx = Math.max(0f, Math.max(first.x() - (second.x() + second.width()), second.x() - (first.x() + first.width())));
    float dy = Math.max(0f, Math.max(first.y() - (second.y() + second.height()), second.y() - (first.y() + first.height())));
    return (float) Math.hypot(dx, dy);
  }

  private boolean isFacingBounds(Actor actor, Sized targetBounds) {
    float targetCenterX = targetBounds.x() + targetBounds.width() / 2f;
    float targetCenterY = targetBounds.y() + targetBounds.height() / 2f;
    float deltaX = targetCenterX - actor.centerX();
    float deltaY = targetCenterY - actor.centerY();

    return switch (actor.getFacing()) {
      case UP -> deltaY <= 0f && Math.abs(deltaY) >= Math.abs(deltaX) * 0.5f;
      case DOWN -> deltaY >= 0f && Math.abs(deltaY) >= Math.abs(deltaX) * 0.5f;
      case LEFT -> deltaX <= 0f && Math.abs(deltaX) >= Math.abs(deltaY) * 0.5f;
      case RIGHT -> deltaX >= 0f && Math.abs(deltaX) >= Math.abs(deltaY) * 0.5f;
    };
  }
}
