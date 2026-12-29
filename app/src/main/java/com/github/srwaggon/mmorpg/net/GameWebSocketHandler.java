package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.actor.ActorRecord;
import com.github.srwaggon.mmorpg.actor.PlayerSessionManager;
import com.github.srwaggon.mmorpg.crafting.RecipeRegistry;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.persistence.JsonRepository;
import com.github.srwaggon.mmorpg.simulation.time.Broadcaster;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.PropRegistry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import io.javalin.websocket.WsCloseContext;
import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsConnectContext;
import io.javalin.websocket.WsContext;
import io.javalin.websocket.WsErrorContext;
import io.javalin.websocket.WsMessageContext;

import static com.github.srwaggon.mmorpg.net.Packet.ActorRecordSummaryPacket;
import static com.github.srwaggon.mmorpg.net.Packet.InventoryStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.JoinErrorPacket;
import static com.github.srwaggon.mmorpg.net.Packet.JoinInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.MapDataPacket;
import static com.github.srwaggon.mmorpg.net.Packet.RecipeSummaryPacket.from;
import static com.github.srwaggon.mmorpg.net.Packet.WelcomePacket;
import static com.github.srwaggon.mmorpg.net.Packet.WorldStatePacket;

public class GameWebSocketHandler implements Broadcaster {

  private static final String PLAYER_ID_ATTRIBUTE = "playerId";

  private final Map<String, WsContext> sessionsByPlayerId = new ConcurrentHashMap<>();
  private final GameState gameState;
  private final PlayerSessionManager sessionManager;
  private final PacketCodec packetCodec;
  private final JsonRepository<ActorRecord, String> actorRepository;
  private final PropRegistry propRegistry;
  private final ItemRegistry itemRegistry;
  private final RecipeRegistry recipeRegistry;

  public GameWebSocketHandler(
      GameState gameState,
      PlayerSessionManager sessionManager,
      PacketCodec packetCodec,
      JsonRepository<ActorRecord, String> actorRepository,
      PropRegistry propRegistry,
      ItemRegistry itemRegistry,
      RecipeRegistry recipeRegistry
  ) {
    this.gameState = gameState;
    this.sessionManager = sessionManager;
    this.packetCodec = packetCodec;
    this.actorRepository = actorRepository;
    this.propRegistry = propRegistry;
    this.itemRegistry = itemRegistry;
    this.recipeRegistry = recipeRegistry;
  }

  public void configure(WsConfig wsConfig) {
    wsConfig.onConnect(this::handleConnect);
    wsConfig.onMessage(this::handleMessage);
    wsConfig.onClose(this::handleClose);
    wsConfig.onError(this::handleError);
  }

  private void handleConnect(WsConnectContext context) {
    System.out.println("Client connected: " + context.sessionId());
  }

  private void handleMessage(WsMessageContext context) {
    packetCodec.decode(context.message()).ifPresent(packet -> {
      if (packet instanceof JoinInputPacket(String rawName)) {
        handleJoin(context, rawName);
        return;
      }

      String playerId = context.attribute(PLAYER_ID_ATTRIBUTE);
      if (playerId != null) {
        sessionManager.enqueueInput(playerId, packet);
      }
    });
  }

  private void handleJoin(WsContext context, String rawName) {
    if (context.attribute(PLAYER_ID_ATTRIBUTE) != null) {
      return;
    }

    switch (sessionManager.join(rawName)) {
      case PlayerSessionManager.JoinResult.Success(var player, var initialMap) -> {
        context.attribute(PLAYER_ID_ATTRIBUTE, player.id);
        sessionsByPlayerId.put(player.id, context);

        List<ActorRecordSummaryPacket> records = actorRepository.findAll().stream()
            .map((ActorRecord record) -> ActorRecordSummaryPacket.from(
                record,
                actorRepository.relativeDirectoryOf(record.id())
            ))
            .toList();

        List<Packet.RecipeSummaryPacket> recipes = recipeRegistry.allRecipes().stream()
            .map(recipe -> from(
                recipe,
                itemRegistry))
            .toList();

        List<Packet.ItemSummaryPacket> itemCatalog = itemRegistry.allItems().stream().map(Packet.ItemSummaryPacket::from).toList();
        sendPacket(context, new WelcomePacket(player.id, records, propRegistry.allDefinitions(), recipes, itemCatalog));
        sendMapData(context, initialMap);
        player.inventoryDirty = false;
        sendPacket(context, InventoryStatePacket.from(player));
        context.enableAutomaticPings(15, TimeUnit.SECONDS);
      }
      case PlayerSessionManager.JoinResult.Failure(String reason) -> {
        sendPacket(context, new JoinErrorPacket(reason));
      }
    }
  }

  private void handleClose(WsCloseContext context) {
    String playerId = context.attribute(PLAYER_ID_ATTRIBUTE);
    if (playerId != null) {
      sessionsByPlayerId.remove(playerId);
      sessionManager.disconnect(playerId);
    }
    System.out.println("Client disconnected: " + context.sessionId());
  }

  private void handleError(WsErrorContext context) {
    System.err.println("WebSocket error [" + context.sessionId() + "]: " + context.error());
  }

  @Override
  public void sendPacket(String actorId, Packet packet) {
    WsContext session = sessionsByPlayerId.get(actorId);
    if (session != null && packet != null) {
      sendPacket(session, packet);
    }
  }

  private void sendMapData(WsContext context, TileMap tileMap) {
    sendPacket(
        context,
        new MapDataPacket(
            tileMap.id,
            TileMap.TILE_SIZE,
            tileMap.getWorldCoordinate().orElse(null),
            tileMap.tiles(),
            tileMap.spawns()
        ));
  }

  private void sendPacket(WsContext context, Packet packet) {
    packetCodec.encode(packet).ifPresent(json -> {
      if (isOpen(context)) {
        context.send(json);
      }
    });
  }

  private static boolean isOpen(WsContext context) {
    return context.session.isOpen();
  }

  @Override
  public void broadcastByMap(Map<String, WorldStatePacket> stateByMap) {
    Map<String, String> encodedJsonByMap = new HashMap<>();

    sessionsByPlayerId.forEach((playerId, session) -> {
      if (!isOpen(session)) {
        return;
      }
      gameState.findActor(playerId).ifPresent(actor -> {
        WorldStatePacket state = stateByMap.get(actor.mapId);
        if (state == null) {
          return;
        }

        String json = encodedJsonByMap.computeIfAbsent(
            actor.mapId,
            ignored -> packetCodec.encode(state).orElse(null)
        );
        sendToPlayer(playerId, json);
      });
    });
  }

  private void sendToPlayer(String playerId, String json) {
    WsContext session = sessionsByPlayerId.get(playerId);
    if (session != null && json != null && isOpen(session)) {
      session.send(json);
    }
  }
}
