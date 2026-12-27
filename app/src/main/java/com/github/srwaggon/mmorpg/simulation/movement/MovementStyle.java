package com.github.srwaggon.mmorpg.simulation.movement;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Collision;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;

public sealed interface MovementStyle
    permits MovementStyle.WalkingMovement, MovementStyle.StationaryMovement {

  void move(GameState gameState, Actor actor, TileMap tileMap, float deltaSeconds);

  @JsonValue
  String typeName();

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  static MovementStyle fromTypeName(String typeName) {
    if (typeName == null || typeName.isBlank()) {
      return WalkingMovement.INSTANCE;
    }
    return switch (typeName.trim().toUpperCase()) {
      case "WALKING" -> WalkingMovement.INSTANCE;
      case "STATIONARY" -> StationaryMovement.INSTANCE;
      default -> throw new IllegalArgumentException("Unknown movementStyle: " + typeName);
    };
  }

  final class WalkingMovement implements MovementStyle {
    public static final WalkingMovement INSTANCE = new WalkingMovement();

    private WalkingMovement() {}

    @Override
    public String typeName() {
      return "WALKING";
    }

    @Override
    public void move(GameState gameState, Actor actor, TileMap tileMap, float deltaSeconds) {
      actor.facing = CardinalDirection.fromVector(actor.velocityX, actor.velocityY, actor.facing);
      float effectiveSpeed = actor.moveSpeed * actor.effectiveMoveSpeedMultiplier();
      float deltaX = actor.velocityX * effectiveSpeed * deltaSeconds;
      float deltaY = actor.velocityY * effectiveSpeed * deltaSeconds;
      Collision.move(gameState, actor, tileMap, deltaX, deltaY);
    }
  }

  final class StationaryMovement implements MovementStyle {
    public static final StationaryMovement INSTANCE = new StationaryMovement();

    private StationaryMovement() {}

    @Override
    public String typeName() {
      return "STATIONARY";
    }

    @Override
    public void move(GameState gameState, Actor actor, TileMap tileMap, float deltaSeconds) {
      actor.facing = CardinalDirection.fromVector(actor.velocityX, actor.velocityY, actor.facing);
    }
  }
}
