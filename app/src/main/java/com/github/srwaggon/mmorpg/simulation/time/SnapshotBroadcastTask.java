package com.github.srwaggon.mmorpg.simulation.time;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatDeliveredEvent;
import com.github.srwaggon.mmorpg.crafting.RecipesUpdatedEvent;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.net.Packet.ActorStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.ContainerClosedPacket;
import com.github.srwaggon.mmorpg.net.Packet.ContainerStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.GameEvent;
import com.github.srwaggon.mmorpg.net.Packet.GroundItemStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.InventorySlotStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.InventoryStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.MapDataPacket;
import com.github.srwaggon.mmorpg.net.Packet.ProjectileStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.PropStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.StationStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.WorldStatePacket;
import com.github.srwaggon.mmorpg.net.WorldEventPacketMapper;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.PropDefinitionsUpdatedEvent;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionEvent;
import com.github.srwaggon.mmorpg.world.prop.profile.ContainerProfile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.github.srwaggon.mmorpg.net.Packet.PropDefinitionsUpdatedPacket;
import static com.github.srwaggon.mmorpg.net.Packet.RecipeSummaryPacket;
import static com.github.srwaggon.mmorpg.net.Packet.RecipesUpdatedPacket;

public class SnapshotBroadcastTask implements TickTask {

  private final Broadcaster broadcaster;
  private final ItemRegistry itemRegistry;
  private final WorldEventPacketMapper worldEventPacketMapper;

  public SnapshotBroadcastTask(
      Broadcaster broadcaster,
      ItemRegistry itemRegistry,
      WorldEventPacketMapper worldEventPacketMapper
  ) {
    this.broadcaster = broadcaster;
    this.itemRegistry = itemRegistry;
    this.worldEventPacketMapper = worldEventPacketMapper;
  }

  @Override
  public void run(GameState gameState, float deltaSeconds, long nowMs) {
    gameState.drainPlayerMapChangedEvents()
        .forEach(event -> {
          TileMap destination = event.destinationMap();
          broadcaster.sendPacket(
              event.playerId(),
              new MapDataPacket(
                  destination.id,
                  TileMap.TILE_SIZE,
                  destination.getWorldCoordinate().orElse(null),
                  destination.tiles(),
                  destination.spawns()
              )
          );
        });

    broadcaster.broadcastByMap(buildSnapshotByMap(gameState));

    for (ChatDeliveredEvent chatEvent : gameState.drainChatEvents()) {
      for (String recipientId : chatEvent.recipientActorIds()) {
        broadcaster.sendPacket(recipientId, chatEvent.message());
      }
    }

    for (PropSessionEvent sessionEvent : gameState.drainPropSessionEvents()) {
      flushPropSessionEvent(sessionEvent);
    }

    for (PropDefinitionsUpdatedEvent event : gameState.drainPropDefinitionEvents()) {
      PropDefinitionsUpdatedPacket packet = new PropDefinitionsUpdatedPacket(event.definitions());
      for (Actor actor : gameState.actors()) {
        if (actor.isPlayerActor()) {
          broadcaster.sendPacket(actor.id, packet);
        }
      }
    }

    for (RecipesUpdatedEvent event : gameState.drainRecipeEvents()) {
      List<RecipeSummaryPacket> summaries = event.recipes().stream()
          .map(r -> RecipeSummaryPacket.from(r, itemRegistry))
          .toList();
      RecipesUpdatedPacket packet = new RecipesUpdatedPacket(summaries);
      for (Actor actor : gameState.actors()) {
        if (actor.isPlayerActor()) {
          broadcaster.sendPacket(actor.id, packet);
        }
      }
    }


    flushDirtyInventories(gameState);
  }

  private void flushPropSessionEvent(PropSessionEvent sessionEvent) {
    switch (sessionEvent) {
      case PropSessionEvent.ContainerUpdated(String recipientId, Prop prop) -> {
        if (prop.containerInventory().isPresent() && prop.definition().containerProfile() != null) {
          broadcaster.sendPacket(recipientId, buildContainerPacket(prop));
        }
      }
      case PropSessionEvent.ContainerClosed(String recipientId, String propId) ->
          broadcaster.sendPacket(recipientId, new ContainerClosedPacket(propId));
      case PropSessionEvent.StationChanged(String recipientId, String propId, String stationType, int tier, String displayName) ->
          broadcaster.sendPacket(recipientId, new StationStatePacket(propId, stationType, tier, displayName));
    }
  }

  private ContainerStatePacket buildContainerPacket(Prop prop) {
    ContainerProfile profile = Objects.requireNonNull(prop.definition().containerProfile());
    Inventory inventory = prop.containerInventory().orElseThrow();
    List<InventorySlotStatePacket> slotPackets = new ArrayList<>();
    List<ItemStack> rawSlots = inventory.slotsSnapshot();
    for (int index = 0; index < rawSlots.size(); index++) {
      ItemStack stack = rawSlots.get(index);
      if (stack != null) {
        slotPackets.add(InventorySlotStatePacket.from(index, stack, false));
      }
    }
    return new ContainerStatePacket(
        prop.id(),
        prop.definition().displayName(),
        profile.allowDeposits(),
        inventory.capacity(),
        slotPackets
    );
  }

  private void flushDirtyInventories(GameState gameState) {
    for (Actor actor : gameState.actors()) {
      if (actor.isPlayerActor() && actor.inventoryDirty) {
        actor.inventoryDirty = false;
        broadcaster.sendPacket(actor.id, InventoryStatePacket.from(actor));
      }
    }
  }

  private Map<String, WorldStatePacket> buildSnapshotByMap(GameState gameState) {
    Map<String, List<ActorStatePacket>> actorsByMap = gameState.actors().stream()
        .filter(Actor::isAlive)
        .collect(Collectors.groupingBy(
            actor -> actor.mapId,
            Collectors.mapping(ActorStatePacket::from, Collectors.toList())
        ));

    Map<String, List<ProjectileStatePacket>> projectilesByMap = gameState.projectiles().stream()
        .collect(Collectors.groupingBy(
            projectile -> projectile.mapId,
            Collectors.mapping(ProjectileStatePacket::from, Collectors.toList())
        ));

    Map<String, List<GroundItemStatePacket>> groundItemsByMap = gameState.groundItems().stream()
        .collect(Collectors.groupingBy(
            GroundItem::mapId,
            Collectors.mapping(GroundItemStatePacket::from, Collectors.toList())
        ));

    Map<String, List<PropStatePacket>> propsByMap = gameState.maps().stream()
        .collect(Collectors.toMap(
            TileMap::id,
            tileMap -> tileMap.props().stream()
                .filter(Prop::isVisible)
                .map(PropStatePacket::from)
                .toList()
        ));

    Map<String, List<GameEvent>> eventsByMap = gameState.drainEvents().stream()
        .map(worldEventPacketMapper::toPacket)
        .filter(Optional::isPresent)
        .map(Optional::get)
        .collect(Collectors.groupingBy(GameEvent::mapId, Collectors.toList()));

    Map<String, WorldStatePacket> snapshots = new HashMap<>();
    for (String mapId : gameState.mapIds()) {
      snapshots.put(
          mapId,
          new WorldStatePacket(
              mapId,
              actorsByMap.getOrDefault(mapId, List.of()),
              projectilesByMap.getOrDefault(mapId, List.of()),
              groundItemsByMap.getOrDefault(mapId, List.of()),
              propsByMap.getOrDefault(mapId, List.of()),
              eventsByMap.getOrDefault(mapId, List.of())
          )
      );
    }

    return snapshots;
  }
}
