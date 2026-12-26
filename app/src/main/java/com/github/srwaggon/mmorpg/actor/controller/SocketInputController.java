package com.github.srwaggon.mmorpg.actor.controller;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.command.CommandChain;
import com.github.srwaggon.mmorpg.item.GroundItemPickupService;
import com.github.srwaggon.mmorpg.item.InventoryActionService;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.net.Packet.PickupItemInputPacket;
import com.github.srwaggon.mmorpg.net.Packet.SetTileSpawnInputPacket;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.Projectile;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static com.github.srwaggon.mmorpg.net.Packet.*;
import static com.github.srwaggon.mmorpg.net.Packet.AttackInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.ChatInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.DropItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.EquipItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.MoveInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.RangedAttackInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SelectTargetInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTilePropertyInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTileWarpInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.UnequipItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.UseItemInputPacket;

public class SocketInputController implements ActorController {

  private final Queue<Packet> incomingPackets = new ConcurrentLinkedQueue<>();
  private final MeleeResolver meleeResolver;
  private final MapEditorService mapEditorService;
  private final CommandChain commandChain;
  private final ChatService chatService;
  private final GroundItemPickupService groundItemPickupService;
  private final InventoryActionService inventoryActionService;

  public SocketInputController(
      MeleeResolver meleeResolver,
      MapEditorService mapEditorService,
      CommandChain commandChain,
      ChatService chatService,
      GroundItemPickupService groundItemPickupService,
      InventoryActionService inventoryActionService
  ) {
    this.meleeResolver = meleeResolver;
    this.mapEditorService = mapEditorService;
    this.commandChain = commandChain;
    this.chatService = chatService;
    this.groundItemPickupService = groundItemPickupService;
    this.inventoryActionService = inventoryActionService;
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
      case AttackInputPacket(CardinalDirection direction) ->
          handleMeleeAttack(gameState, actor, nowMs, direction);
      case ChatInputPacket(String rawText) -> handleChat(gameState, actor, rawText);
      case DropItemInputPacket(int inventorySlotIndex, int quantity) ->
          handleDropItemPacket(gameState, actor, nowMs, inventorySlotIndex, quantity);
      case EquipItemInputPacket(int inventorySlotIndex) ->
          handleEquipItemPacket(actor, inventorySlotIndex);
      case MoveInputPacket(float dx, float dy) -> handleMove(actor, dx, dy);
      case MoveInventoryItemInputPacket(int fromSlotIndex, int toSlotIndex) ->
          inventoryActionService.moveSlot(actor, fromSlotIndex, toSlotIndex);
      case PickupItemInputPacket(String groundItemId) ->
          handleGroundPickup(gameState, actor, groundItemId);
      case RangedAttackInputPacket(CardinalDirection direction) ->
          handleRangedAttack(gameState, actor, nowMs, direction);
      case SelectTargetInputPacket(String targetActorId) ->
          handleSelectTargetPacket(actor, targetActorId);
      case SetTilePropertyInputPacket setTilePropertyInputPacket ->
          handlePacketUpdate(gameState, actor, setTilePropertyInputPacket);
      case SetTileSpawnInputPacket spawnPacket -> handleSetTileSpawn(gameState, actor, spawnPacket);
      case SetTileWarpInputPacket warpPacket -> handleSetTileWarp(gameState, actor, warpPacket);
      case UnequipItemInputPacket(EquipmentSlot slot) -> handleUnequipItemPacket(actor, slot);
      case UseItemInputPacket(int inventorySlotIndex) ->
          handleUseItemPacket(actor, inventorySlotIndex);
      default -> {
      }
    }
  }

  private void handleUseItemPacket(Actor actor, int inventorySlotIndex) {
    inventoryActionService.useSlot(actor, inventorySlotIndex);
  }

  private void handleUnequipItemPacket(Actor actor, EquipmentSlot slot) {
    inventoryActionService.unequipSlot(actor, slot);
  }

  private void handleDropItemPacket(GameState gameState, Actor actor, long nowMs, int inventorySlotIndex, int quantity) {
    inventoryActionService.dropFromSlot(gameState, actor, inventorySlotIndex, quantity, nowMs);
  }

  private void handleEquipItemPacket(Actor actor, int inventorySlotIndex) {
    inventoryActionService.equipFromSlot(actor, inventorySlotIndex);
  }

  private boolean handleGroundPickup(GameState gameState, Actor actor, String groundItemId) {
    return groundItemPickupService.tryPickup(gameState, actor, groundItemId);
  }

  private static void handleMove(Actor actor, float dx, float dy) {
    if (actor.isAlive()) {
      actor.velocityX = Math.clamp(dx, -1f, 1f);
      actor.velocityY = Math.clamp(dy, -1f, 1f);
    }
  }

  private void handleMeleeAttack(GameState gameState, Actor actor, long nowMs, CardinalDirection direction) {
    meleeResolver.meleeAttack(gameState, actor, direction, nowMs);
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
