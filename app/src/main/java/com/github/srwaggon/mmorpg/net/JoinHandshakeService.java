package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.actor.ActorRecord;
import com.github.srwaggon.mmorpg.crafting.RecipeRegistry;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.net.Packet.ActorRecordSummaryPacket;
import com.github.srwaggon.mmorpg.net.Packet.InventoryStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.ItemSummaryPacket;
import com.github.srwaggon.mmorpg.net.Packet.MapDataPacket;
import com.github.srwaggon.mmorpg.net.Packet.RecipeSummaryPacket;
import com.github.srwaggon.mmorpg.net.Packet.WelcomePacket;
import com.github.srwaggon.mmorpg.persistence.JsonRepository;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.PropRegistry;

import java.util.List;
import java.util.Objects;

import io.javalin.websocket.WsContext;

public class JoinHandshakeService {

  private final PlayerSessionRegistry sessionRegistry;
  private final JsonRepository<ActorRecord, String> actorRepository;
  private final PropRegistry propRegistry;
  private final ItemRegistry itemRegistry;
  private final RecipeRegistry recipeRegistry;

  public JoinHandshakeService(
      PlayerSessionRegistry sessionRegistry,
      JsonRepository<ActorRecord, String> actorRepository,
      PropRegistry propRegistry,
      ItemRegistry itemRegistry,
      RecipeRegistry recipeRegistry
  ) {
    this.sessionRegistry = Objects.requireNonNull(sessionRegistry);
    this.actorRepository = Objects.requireNonNull(actorRepository);
    this.propRegistry = Objects.requireNonNull(propRegistry);
    this.itemRegistry = Objects.requireNonNull(itemRegistry);
    this.recipeRegistry = Objects.requireNonNull(recipeRegistry);
  }

  public void sendInitialState(WsContext context, Actor player, TileMap initialMap) {
    List<ActorRecordSummaryPacket> records = actorRepository.findAll().stream()
        .map(record -> ActorRecordSummaryPacket.from(
            record,
            actorRepository.relativeDirectoryOf(record.id())
        ))
        .toList();

    List<RecipeSummaryPacket> recipes = recipeRegistry.allRecipes().stream()
        .map(recipe -> RecipeSummaryPacket.from(recipe, itemRegistry))
        .toList();

    List<ItemSummaryPacket> itemCatalog = itemRegistry.allItems().stream()
        .map(ItemSummaryPacket::from)
        .toList();

    sessionRegistry.sendPacket(
        context,
        new WelcomePacket(player.id, records, propRegistry.allDefinitions(), recipes, itemCatalog)
    );

    sessionRegistry.sendPacket(
        context,
        new MapDataPacket(
            initialMap.id,
            TileMap.TILE_SIZE,
            initialMap.getWorldCoordinate().orElse(null),
            initialMap.tiles(),
            initialMap.spawns()
        )
    );

    player.inventoryDirty = false;
    sessionRegistry.sendPacket(context, InventoryStatePacket.from(player));
  }
}
