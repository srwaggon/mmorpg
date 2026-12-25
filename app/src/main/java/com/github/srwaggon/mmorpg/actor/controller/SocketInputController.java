package com.github.srwaggon.mmorpg.actor.controller;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.combat.Projectile;
import com.github.srwaggon.mmorpg.commands.CommandChain;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.net.Packet.SetTileSpawnInputPacket;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.utilities.Identities;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static com.github.srwaggon.mmorpg.net.Packet.AttackInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.ChatInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.MoveInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.RangedAttackInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SelectTargetInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTilePropertyInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTileWarpInputPacket;

public class SocketInputController implements ActorController {

  private static final long ATTACK_COOLDOWN_MS = 400L;
  private static final int SLASH_DAMAGE = 25;

  private final Queue<Packet> incomingPackets = new ConcurrentLinkedQueue<>();
  private final MeleeResolver meleeResolver;
  private final MapEditorService mapEditorService;
  private final CommandChain commandChain;
  private final ChatService chatService;


  public SocketInputController(
      MeleeResolver meleeResolver,
      MapEditorService mapEditorService,
      CommandChain commandChain,
      ChatService chatService
  ) {
    this.meleeResolver = meleeResolver;
    this.mapEditorService = mapEditorService;
    this.commandChain = commandChain;
    this.chatService = chatService;
  }

  public void enqueue(Packet packet) {
    incomingPackets.add(packet);
  }

  @Override
  public void update(GameState gameState, Actor actor, long nowMs) {
    Packet packet;
    while ((packet = incomingPackets.poll()) != null) {
      applyPacket(gameState, actor, packet, nowMs);
    }
  }

  private void applyPacket(GameState gameState, Actor actor, Packet packet, long nowMs) {
    switch (packet) {
      case MoveInputPacket(float dx, float dy) ->
          handleMove(actor, dx, dy);
      case AttackInputPacket(CardinalDirection direction) ->
          handleMeleeAttack(gameState, actor, nowMs, direction);
      case RangedAttackInputPacket(CardinalDirection direction) ->
          handleRangedAttack(gameState, actor, nowMs, direction);
      case ChatInputPacket(String rawText) ->
          handleChat(gameState, actor, rawText);
      case SelectTargetInputPacket(String targetActorId) ->
        handleSelectTargetPacket(actor, targetActorId);
      case SetTileWarpInputPacket warpPacket ->
          handleSetTileWarp(gameState, actor, warpPacket);
      case SetTilePropertyInputPacket setTilePropertyInputPacket ->
        handlePacketUpdate(gameState, actor, setTilePropertyInputPacket);
      case SetTileSpawnInputPacket spawnPacket ->
          handleSetTileSpawn(gameState, actor, spawnPacket);
      default -> {}
    }
  }

  private static void handleMove(Actor actor, float dx, float dy) {
    if (actor.isAlive()) {
      actor.velocityX = Math.clamp(dx, -1f, 1f);
      actor.velocityY = Math.clamp(dy, -1f, 1f);
    }
  }

  private void handleMeleeAttack(GameState gameState, Actor actor, long nowMs, CardinalDirection direction) {
    if (actor.isAlive()) {
      if (nowMs - actor.lastAttackTimeMs >= ATTACK_COOLDOWN_MS) {
        actor.lastAttackTimeMs = nowMs;
        meleeResolver.meleeAttack(gameState, actor, direction, SLASH_DAMAGE, nowMs);
      }
    }
  }

  private void handleChat(GameState gameState, Actor actor, String rawText) {
    if (commandChain.tryDispatch(gameState, actor, rawText)) {
      return;
    }
    chatService.speak(gameState, actor, rawText);
  }

  private static void handleRangedAttack(GameState gameState, Actor actor, long nowMs, CardinalDirection direction) {
    if (actor.isAlive()) {
      String projectileId = Identities.newUnique("projectile-", "");
      long lifetime = 1500;
      Projectile projectile = new Projectile(
          projectileId,
          actor.id,
          actor.factions,
          actor.mapId,
          "arrow",
          direction,
          32,
          32,
          actor.centerX(),
          actor.centerY(),
          direction.isHorizontal() ? 1f : 4f,
          direction.isHorizontal() ? 4f : 1f,
          direction.stepX * 420f,
          direction.stepY * 420f,
          18,
          nowMs + lifetime
      );
      gameState.addProjectile(projectile);
    }
  }

  private void handleSelectTargetPacket(Actor actor, String targetActorId) {
    actor.targetActorId = targetActorId;
  }

  private void handleSetTileWarp(GameState gameState, Actor actor, SetTileWarpInputPacket warpPacket) {
    gameState.getMap(actor.mapId).ifPresent(tileMap ->
        mapEditorService.setTileWarp(
            gameState,
            tileMap,
            warpPacket.tileX(),
            warpPacket.tileY(),
            warpPacket.targetMapId(),
            warpPacket.worldCoordinate(),
            warpPacket.targetTileX(),
            warpPacket.targetTileY()
        )
    );
  }


  private void handlePacketUpdate(GameState gameState, Actor actor, SetTilePropertyInputPacket packet) {
    mapEditorService.setTileProperties(
        gameState,
        actor.mapId,
        packet.tileX(),
        packet.tileY(),
        packet.spriteId(),
        packet.foregroundSpriteId(),
        packet.blocksWalking(),
        packet.blocksFlying()
    );
  }

  private void handleSetTileSpawn(GameState gameState, Actor actor, SetTileSpawnInputPacket spawnPacket) {
    gameState.getMap(actor.mapId).ifPresent(tileMap ->
        mapEditorService.setTileSpawn(
            gameState,
            tileMap,
            spawnPacket.tileX(),
            spawnPacket.tileY(),
            spawnPacket.templateId(),
            spawnPacket.nameOverride()
        )
    );
  }
}
