package com.github.srwaggon.mmorpg.commands;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.tile.TileMap;

import java.util.List;
import java.util.Optional;

final class TeleportCommandParser {

  record SubjectAndArgs(Actor subject, List<String> remainingArgs) {}

  private TeleportCommandParser() {}

  static SubjectAndArgs resolveSubject(GameState gameState, Actor sender, List<String> arguments) {
    if (arguments.size() >= 2) {
      Optional<Actor> targetPlayer = findOnlinePlayer(gameState, arguments.get(0));
      if (targetPlayer.isPresent()) {
        return new SubjectAndArgs(targetPlayer.get(), arguments.subList(1, arguments.size()));
      }
    }
    return new SubjectAndArgs(sender, arguments);
  }

  static Optional<Actor> findOnlinePlayer(GameState gameState, String rawName) {
    if (rawName == null || rawName.isBlank()) {
      return Optional.empty();
    }
    return gameState.findActor(rawName.trim().toLowerCase())
        .filter(Actor::isPlayerActor);
  }

  static float parseTilePixels(String rawTile, float actorSizePixels) {
    try {
      int tileIndex = Integer.parseInt(rawTile);
      return tileIndex * TileMap.TILE_SIZE + (TileMap.TILE_SIZE - actorSizePixels) / 2f;
    } catch (NumberFormatException exception) {
      return Float.NaN;
    }
  }
}
