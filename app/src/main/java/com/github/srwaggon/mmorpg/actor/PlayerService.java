package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.actor.controller.ActorController;
import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Collision;
import com.github.srwaggon.mmorpg.world.GameState;

import org.jspecify.annotations.NonNull;

import static com.github.srwaggon.mmorpg.actor.PlayerProfileRecord.DEFAULT_SPAWN_MAP;
import static com.github.srwaggon.mmorpg.actor.PlayerProfileRecord.DEFAULT_SPRITE_ID;

public class PlayerService {

  private final Repository<PlayerProfileRecord, String> profileRepository;
  private final PlayerProfileSerializer playerProfileSerializer;

  public PlayerService(
      Repository<PlayerProfileRecord, String> profileRepository,
      PlayerProfileSerializer playerProfileSerializer
  ) {
    this.profileRepository = profileRepository;
    this.playerProfileSerializer = playerProfileSerializer;
  }

  public Actor loadOrCreatePlayer(GameState gameState, String playerId, String displayName, ActorController controller) {
    PlayerProfileRecord profile = profileRepository.findById(playerId)
        .orElseGet(PlayerProfileRecord::createDefaultProfile);
    profile.setId(playerId);

    profileRepository.save(profile);

    Actor actor = playerProfileSerializer.hydrate(profile)
        .withName(displayName)
        .withController(controller)
        .withFactions(profile.getFactions() != null ? profile.getFactions() : FactionMembership.of("player"))
        .withHitPoints(profile.getHitPoints() > 0 ? profile.getHitPoints() : profile.getHitPointsMaximum())
        .withMoveSpeed(profile.getMoveSpeed() > 0f ? profile.getMoveSpeed() : Actor.DEFAULT_MOVE_SPEED)
        .withRespawnDelayMs(PlayerProfileRecord.DEFAULT_RESPAWN_DELAY_MS)
        .withSpriteId(profile.getSpriteId() != null ? profile.getSpriteId() : DEFAULT_SPRITE_ID)
        .withMapId(profile.getMapId() != null ? profile.getMapId() : DEFAULT_SPAWN_MAP)
        ;

    if (isStuck(gameState, actor)) {
      actor.unstuck();
    }

    return actor;
  }

  public void saveActor(Actor playerActor) {
    if (playerActor == null || !playerActor.isPlayerActor()) {
      return;
    }
    PlayerProfileRecord profile = playerProfileSerializer.serialize(playerActor);
    profileRepository.save(profile);
  }

  public void saveAll(GameState gameState) {
    gameState.actors().stream()
        .filter(Actor::isPlayerActor)
        .forEach(this::saveActor);
  }

  private static @NonNull Boolean isStuck(GameState gameState, Actor actor) {
    return gameState.getOrLoadMap(actor.getMapId())
        .map(map -> Collision.isBlockedAt(gameState, map, actor))
        .orElse(true);
  }

}
