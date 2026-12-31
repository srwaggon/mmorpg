package com.github.srwaggon.mmorpg.world.prop.door;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Sized;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionBehavior;

import java.util.Objects;

public class DoorInteractionBehavior implements PropInteractionBehavior {

  private final ChatService chatService;

  public DoorInteractionBehavior(ChatService chatService) {
    this.chatService = Objects.requireNonNull(chatService);
  }

  @Override
  public boolean supports(Prop prop) {
    return prop.definition().doorProfile() != null;
  }

  @Override
  public boolean interact(GameState gameState, Actor actor, Prop prop, long nowMs) {
    DoorProfile door = prop.definition().doorProfile();
    if (door == null || !prop.isActive()) {
      return false;
    }

    // If closing the door would make it solid, ensure no living actor is standing in the doorway
    if (prop.isOpen() && prop.definition().hasSolidCollision() && !door.blocksWalkingWhenOpen()) {
      boolean blockedByActor = prop.activeWalkingCollisionBounds()
          .map(bounds -> isAnyActorOverlapping(gameState, prop.mapId(), bounds))
          .orElse(false);
      if (blockedByActor) {
        chatService.sendSystemToActor(gameState, actor, "Something is blocking the doorway.");
        return true;
      }
    }

    boolean toggled = prop.toggleDoor(nowMs);
    if (toggled && !prop.isOpen() && prop.isAutoRelockEnabled()) {
      prop.lock();
    }
    return toggled;
  }

  private boolean isAnyActorOverlapping(GameState gameState, String mapId, Sized bounds) {
    for (Actor other : gameState.actorsOnMap(mapId)) {
      if (!other.isAlive()) {
        continue;
      }
      boolean overlaps = other.x() < bounds.x() + bounds.width()
          && other.x() + other.width() > bounds.x()
          && other.y() < bounds.y() + bounds.height()
          && other.y() + other.height() > bounds.y();
      if (overlaps) {
        return true;
      }
    }
    return false;
  }
}
