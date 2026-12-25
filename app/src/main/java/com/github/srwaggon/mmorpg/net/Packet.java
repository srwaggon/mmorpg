package com.github.srwaggon.mmorpg.net;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.actor.SpriteAnchor;
import com.github.srwaggon.mmorpg.combat.Projectile;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;

import java.util.List;
import java.util.Set;

import jakarta.annotation.Nullable;


@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    // Server --> Client
    @JsonSubTypes.Type(value = Packet.JoinInputPacket.class, name = "JOIN"),
    @JsonSubTypes.Type(value = Packet.WelcomePacket.class, name = "WELCOME"),
    @JsonSubTypes.Type(value = Packet.MapDataPacket.class, name = "MAP_DATA"),
    @JsonSubTypes.Type(value = Packet.WorldStatePacket.class, name = "STATE"),
    @JsonSubTypes.Type(value = Packet.ChatMessagePacket.class, name = "CHAT_MESSAGE"),
    // Client --> Server
    @JsonSubTypes.Type(value = Packet.JoinErrorPacket.class, name = "JOIN_ERROR"),
    @JsonSubTypes.Type(value = Packet.MoveInputPacket.class, name = "MOVE"),
    @JsonSubTypes.Type(value = Packet.AttackInputPacket.class, name = "ATTACK"),
    @JsonSubTypes.Type(value = Packet.RangedAttackInputPacket.class, name = "RANGED_ATTACK"),
    @JsonSubTypes.Type(value = Packet.PaintTileInputPacket.class, name = "PAINT_TILE"),
    @JsonSubTypes.Type(value = Packet.ChatInputPacket.class, name = "CHAT"),
    @JsonSubTypes.Type(value = Packet.SelectTargetInputPacket.class, name = "SELECT_TARGET"),
    @JsonSubTypes.Type(value = Packet.SetTileWarpInputPacket.class, name = "SET_TILE_WARP"),
    @JsonSubTypes.Type(value = Packet.SetTilePropertyInputPacket.class, name = "SET_TILE_PROPERTIES")
})
public sealed interface Packet {

  // Server --> Client
  record JoinInputPacket(String playerName) implements Packet {}

  record WelcomePacket(String id) implements Packet {}

  record MapDataPacket(
      String mapId,
      int tileSize,
      WorldCoordinate worldCoordinate,
      Tile[][] tiles
  ) implements Packet {}

  record ActorStatePacket(
      String id,
      String name,
      String color,
      Set<String> factions,
      int x,
      int y,
      int width,
      int height,
      String spriteId,
      int renderWidth,
      int renderHeight,
      SpriteAnchor spriteAnchor,
      CardinalDirection facing,
      int hitPoints,
      int hitPointsMaximum,
      boolean isAlive,
      String targetActorId,
      boolean isMoving
  ) implements Packet {
    public static ActorStatePacket from(Actor actor) {
      return new ActorStatePacket(
          actor.id,
          actor.name,
          actor.color,
          actor.factions.factionIds(),
          Math.round(actor.x),
          Math.round(actor.y),
          Math.round(actor.width),
          Math.round(actor.height),
          actor.spriteId,
          Math.round(actor.renderWidth),
          Math.round(actor.renderHeight),
          actor.spriteAnchor,
          actor.facing,
          actor.hitPoints,
          actor.hitPointsMaximum,
          actor.isAlive(),
          actor.targetActorId,
          actor.isMoving()
      );
    }
  }

  record ProjectileStatePacket(
      String id,
      String spriteId,
      int renderWidth,
      int renderHeight,
      CardinalDirection facing,
      int x,
      int y,
      int width,
      int height
  ) {
    public static ProjectileStatePacket from(Projectile projectile) {
      return new ProjectileStatePacket(
          projectile.id,
          projectile.spriteId,
          Math.round(projectile.renderWidth),
          Math.round(projectile.renderHeight),
          projectile.facing,
          Math.round(projectile.x),
          Math.round(projectile.y),
          Math.round(projectile.width),
          Math.round(projectile.height)
      );
    }
  }

  record WorldStatePacket(
      String mapId,
      List<ActorStatePacket> actors,
      List<ProjectileStatePacket> projectiles,
      List<GameEvent> events
  ) implements Packet {}

  record ChatMessagePacket(
      String channelId,
      String senderId,
      String senderName,
      String colorHex,
      String text,
      boolean showSpeechBubble
  ) implements Packet {}

  @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
  @JsonSubTypes({
      @JsonSubTypes.Type(value = SlashEvent.class, name = "SLASH"),
      @JsonSubTypes.Type(value = DamageEvent.class, name = "DAMAGE"),
      @JsonSubTypes.Type(value = TileUpdatedEvent.class, name = "TILE_UPDATED")
  })
  sealed interface GameEvent {
    String mapId();
  }

  record SlashEvent(
      String attackerId,
      String mapId,
      float x,
      float y,
      float angle,
      float radius
  ) implements GameEvent {}

  record DamageEvent(
      String mapId,
      String targetId,
      int amount,
      float x,
      float y
  ) implements GameEvent {}

  record RemoteTargetActionEvent(
      String actorId,
      String mapId,
      String targetId,
      float targetX,
      float targetY,
      String spriteId,
      int damage
  ) implements GameEvent {}

  record TileUpdatedEvent(
      String mapId,
      int tileX,
      int tileY,
      Tile tile
  ) implements GameEvent {}

  // Client --> Server
  record JoinErrorPacket(String reason) implements Packet {}

  record MoveInputPacket(float dx, float dy) implements Packet {}

  record AttackInputPacket(CardinalDirection direction) implements Packet {}

  record RangedAttackInputPacket(CardinalDirection direction) implements Packet {}

  record PaintTileInputPacket(int tileX, int tileY, String tileTemplateId) implements Packet {}

  record ChatInputPacket(String rawText) implements Packet {}

  record SelectTargetInputPacket(String targetActorId) implements Packet {}

  record SetTileWarpInputPacket(
      int tileX,
      int tileY,
      String targetMapId,
      int targetTileX,
      int targetTileY
  ) implements Packet {}

  record SetTilePropertyInputPacket(
      int tileX,
      int tileY,
      @Nullable String spriteId,
      @Nullable Boolean blocksWalking,
      @Nullable Boolean blocksFlying
  ) implements Packet {}
}
