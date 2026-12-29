package com.github.srwaggon.mmorpg.world;

import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;

import java.util.List;

public sealed interface WorldEvent {
  String mapId();

  record SlashPerformed(
      String attackerId,
      String mapId,
      float x,
      float y,
      float angle,
      float radius
  ) implements WorldEvent {}

  record AttackBlocked(
      String mapId,
      String defenderId,
      float x,
      float y
  ) implements WorldEvent {}

  record DamageDealt(
      String mapId,
      String targetId,
      int amount,
      float x,
      float y
  ) implements WorldEvent {}

  record AttackParried(
      String mapId,
      String defenderId,
      float x,
      float y
  ) implements WorldEvent {}

  record TileUpdated(
      String mapId,
      int tileX,
      int tileY,
      Tile tile
  ) implements WorldEvent {}

  record MapSpawnsUpdated(
      String mapId,
      List<ActorSpawn> spawns
  ) implements WorldEvent {}
}
