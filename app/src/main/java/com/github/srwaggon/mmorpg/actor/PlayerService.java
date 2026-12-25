package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.actor.controller.ActorController;
import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Collision;
import com.github.srwaggon.mmorpg.simulation.movement.MovementStyle;
import com.github.srwaggon.mmorpg.world.GameState;

import org.jspecify.annotations.NonNull;

import java.util.concurrent.ThreadLocalRandom;

public class PlayerService {
  private static final String[] COLORS = {"#4ade80", "#60a5fa", "#f87171", "#fbbf24", "#c084fc"};
  private static final String DEFAULT_SPRITE_ID = "rabbit";
  private static final String DEFAULT_SPAWN_MAP = "starter-arena";
  private static final float DEFAULT_SPAWN_X = 380f;
  private static final float DEFAULT_SPAWN_Y = 280f;
  private static final int DEFAULT_MAX_HP = 100;
  private static final long DEFAULT_RESPAWN_DELAY_MS = 5000L;
  public static final int DEFAULT_SIZE = 32;

  private final Repository<PlayerProfile, String> profileRepository;

  public PlayerService(Repository<PlayerProfile, String> profileRepository) {
    this.profileRepository = profileRepository;
  }

  public Actor loadOrCreatePlayer(GameState gameState, String playerId, String displayName, ActorController controller) {
    PlayerProfile profile = profileRepository.findById(playerId)
        .orElseGet(() -> createDefaultProfile(playerId, displayName));

    Actor actor = hydrateActor(profile, displayName, controller);

    if (isStuck(gameState, actor)) {
      actor.unstuck();
    }

    return actor;
  }

  public void saveActor(Actor playerActor) {
    if (playerActor == null || !playerActor.isPlayerActor()) {
      return;
    }
    PlayerProfile profile = PlayerProfile.fromActor(playerActor);
    profileRepository.save(profile);
  }

  public void saveAll(GameState gameState) {
    gameState.actors().stream()
        .filter(Actor::isPlayerActor)
        .forEach(this::saveActor);
  }

  private PlayerProfile createDefaultProfile(String playerId, String displayName) {
    PlayerProfile profile = new PlayerProfile();
    profile.setId(playerId);
    profile.setColor(randomColor());
    profile.setFactions(FactionMembership.of("player"));
    profile.setHitPoints(DEFAULT_MAX_HP);
    profile.setHitPointsMaximum(DEFAULT_MAX_HP);
    profile.setMapId(DEFAULT_SPAWN_MAP);
    profile.setMoveSpeed(Actor.DEFAULT_MOVE_SPEED);
    profile.setMovementStyle(MovementStyle.WalkingMovement.INSTANCE);
    profile.setName(displayName);
    profile.setSpawnMapId(DEFAULT_SPAWN_MAP);
    profile.setSpawnX(DEFAULT_SPAWN_X);
    profile.setSpawnY(DEFAULT_SPAWN_Y);
    profile.setRenderHeight(DEFAULT_SIZE);
    profile.setRenderWidth(DEFAULT_SIZE);
    profile.setSpriteId(DEFAULT_SPRITE_ID);
    profile.setWidth(DEFAULT_SIZE);
    profile.setHeight(DEFAULT_SIZE);
    profile.setX(DEFAULT_SPAWN_X);
    profile.setY(DEFAULT_SPAWN_Y);
    return profileRepository.save(profile);
  }

  private Actor hydrateActor(
      PlayerProfile profile,
      String displayName,
      ActorController controller
  ) {
    return new Actor()
        .withId(profile.getId())
        .withColor(profile.getColor())
        .withController(controller)
        .withFactions(profile.getFactions() != null ? profile.getFactions() : FactionMembership.of("player"))
        .withHitPointsMaximum(profile.getHitPointsMaximum())
        .withHitPoints(profile.getHitPoints() > 0 ? profile.getHitPoints() : profile.getHitPointsMaximum())
        .withMoveSpeed(profile.getMoveSpeed() > 0f ? profile.getMoveSpeed() : Actor.DEFAULT_MOVE_SPEED)
        .withMovementStyle(profile.getMovementStyle())
        .withName(displayName)
        .withRespawnDelayMs(DEFAULT_RESPAWN_DELAY_MS)
        .withRenderWidth(profile.getRenderWidth())
        .withRenderHeight(profile.getRenderHeight())
        .withSpawnMapId(profile.getSpawnMapId())
        .withSpawnX(profile.getSpawnX())
        .withSpawnY(profile.getSpawnY())
        .withSpriteId(profile.getSpriteId() != null ? profile.getSpriteId() : DEFAULT_SPRITE_ID)
        .withWidth(profile.getWidth())
        .withHeight(profile.getHeight())
        .withMapId(profile.getMapId() != null ? profile.getMapId() : DEFAULT_SPAWN_MAP)
        .withX(profile.getX())
        .withY(profile.getY());
  }

  private static @NonNull Boolean isStuck(GameState gameState, Actor actor) {
    return gameState.getOrLoadMap(actor.getMapId())
        .map(map -> Collision.isBlockedAt(gameState, map, actor))
        .orElse(true);
  }

  private String randomColor() {
    return COLORS[ThreadLocalRandom.current().nextInt(COLORS.length)];
  }
}
