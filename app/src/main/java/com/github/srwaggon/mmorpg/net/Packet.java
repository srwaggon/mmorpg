package com.github.srwaggon.mmorpg.net;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.actor.ActorRecord;
import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.crafting.RecipeDefinition;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;
import com.github.srwaggon.mmorpg.item.ground.GroundItem;
import com.github.srwaggon.mmorpg.item.inventory.TransferDirection;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.simulation.combat.Projectile;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.SpriteAnchor;
import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.PropDefinition;
import com.github.srwaggon.mmorpg.world.prop.profile.InteractionProfile;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import jakarta.annotation.Nullable;

import static com.github.srwaggon.mmorpg.net.Packet.*;
import static com.github.srwaggon.mmorpg.net.Packet.AttackInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.BlockInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.ChatInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.ChatMessagePacket;
import static com.github.srwaggon.mmorpg.net.Packet.ClosePropSessionInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.ContainerClosedPacket;
import static com.github.srwaggon.mmorpg.net.Packet.ContainerStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.DropItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.EquipItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.InteractInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.InventoryStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.JoinErrorPacket;
import static com.github.srwaggon.mmorpg.net.Packet.JoinInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.MapDataPacket;
import static com.github.srwaggon.mmorpg.net.Packet.MoveInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.MoveInventoryItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.PickupItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.PlacePropInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.PropDefinitionsUpdatedPacket;
import static com.github.srwaggon.mmorpg.net.Packet.RemovePropInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SavePropDefinitionInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SelectTargetInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTilePropertyInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTileSpawnInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTileWarpInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.StationStatePacket;
import static com.github.srwaggon.mmorpg.net.Packet.TransferContainerItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.UnequipItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.UseItemInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.WelcomePacket;
import static com.github.srwaggon.mmorpg.net.Packet.WorldStatePacket;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    // Server --> Client
    @JsonSubTypes.Type(value = ChatMessagePacket.class, name = "CHAT_MESSAGE"),
    @JsonSubTypes.Type(value = ContainerStatePacket.class, name = "CONTAINER_STATE"),
    @JsonSubTypes.Type(value = ContainerClosedPacket.class, name = "CONTAINER_CLOSED"),
    @JsonSubTypes.Type(value = InventoryStatePacket.class, name = "INVENTORY_STATE"),
    @JsonSubTypes.Type(value = JoinErrorPacket.class, name = "JOIN_ERROR"),
    @JsonSubTypes.Type(value = MapDataPacket.class, name = "MAP_DATA"),
    @JsonSubTypes.Type(value = PropDefinitionsUpdatedPacket.class, name = "PROP_DEFINITIONS_UPDATED"),
    @JsonSubTypes.Type(value = RecipesUpdatedPacket.class, name = "RECIPES_UPDATED"),
    @JsonSubTypes.Type(value = StationStatePacket.class, name = "STATION_STATE"),
    @JsonSubTypes.Type(value = WelcomePacket.class, name = "WELCOME"),
    @JsonSubTypes.Type(value = WorldStatePacket.class, name = "STATE"),
    // Client --> Server
    @JsonSubTypes.Type(value = AttackInputPacket.class, name = "ATTACK"),
    @JsonSubTypes.Type(value = BlockInputPacket.class, name = "BLOCK"),
    @JsonSubTypes.Type(value = ChatInputPacket.class, name = "CHAT"),
    @JsonSubTypes.Type(value = ClosePropSessionInputPacket.class, name = "CLOSE_PROP_SESSION"),
    @JsonSubTypes.Type(value = CraftItemInputPacket.class, name = "CRAFT_ITEM"),
    @JsonSubTypes.Type(value = DropItemInputPacket.class, name = "DROP_ITEM"),
    @JsonSubTypes.Type(value = EquipItemInputPacket.class, name = "EQUIP_ITEM"),
    @JsonSubTypes.Type(value = InteractInputPacket.class, name = "INTERACT"),
    @JsonSubTypes.Type(value = JoinInputPacket.class, name = "JOIN"),
    @JsonSubTypes.Type(value = MoveInputPacket.class, name = "MOVE"),
    @JsonSubTypes.Type(value = MoveInventoryItemInputPacket.class, name = "MOVE_INVENTORY_ITEM"),
    @JsonSubTypes.Type(value = PickupItemInputPacket.class, name = "PICKUP_ITEM"),
    @JsonSubTypes.Type(value = PlacePropInputPacket.class, name = "PLACE_PROP"),
    @JsonSubTypes.Type(value = RemovePropInputPacket.class, name = "REMOVE_PROP"),
    @JsonSubTypes.Type(value = SavePropDefinitionInputPacket.class, name = "SAVE_PROP_DEFINITION"),
    @JsonSubTypes.Type(value = SaveRecipeDefinitionInputPacket.class, name = "SAVE_RECIPE_DEFINITION"),
    @JsonSubTypes.Type(value = SelectTargetInputPacket.class, name = "SELECT_TARGET"),
    @JsonSubTypes.Type(value = SetTilePropertyInputPacket.class, name = "SET_TILE_PROPERTIES"),
    @JsonSubTypes.Type(value = SetTileSpawnInputPacket.class, name = "SET_TILE_SPAWN"),
    @JsonSubTypes.Type(value = SetTileWarpInputPacket.class, name = "SET_TILE_WARP"),
    @JsonSubTypes.Type(value = UnequipItemInputPacket.class, name = "UNEQUIP_ITEM"),
    @JsonSubTypes.Type(value = UseItemInputPacket.class, name = "USE_ITEM"),
    @JsonSubTypes.Type(value = TransferContainerItemInputPacket.class, name = "TRANSFER_CONTAINER_ITEM"),
})
public sealed interface Packet {

  // Server --> Client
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
      @Nullable String shieldSpriteId,
      int renderWidth,
      int renderHeight,
      SpriteAnchor spriteAnchor,
      CardinalDirection facing,
      int hitPoints,
      int hitPointsMaximum,
      boolean isAlive,
      String targetActorId,
      boolean isMoving,
      boolean isBlocking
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
          actor.resolveBlockingSpriteId(),
          Math.round(actor.renderWidth),
          Math.round(actor.renderHeight),
          actor.spriteAnchor,
          actor.facing,
          actor.hitPoints,
          actor.hitPointsMaximum,
          actor.isAlive(),
          actor.targetActorId,
          actor.isMoving(),
          actor.isBlocking()
      );
    }

  }

  record ActorRecordSummaryPacket(
      String id,
      String name,
      String categoryPath,
      Set<String> factions,
      long respawnDelayMs,
      @Nullable String spriteId,
      @Nullable String color,
      int renderWidth,
      int renderHeight
  ) {
    public static ActorRecordSummaryPacket from(ActorRecord record, String categoryPath) {
      Set<String> factionIds = record.factions() != null
          ? record.factions().factionIds()
          : Set.of();
      int width = Math.round(record.renderWidth() > 0f ? record.renderWidth() : record.width());
      int height = Math.round(record.renderHeight() > 0f ? record.renderHeight() : record.height());
      return new ActorRecordSummaryPacket(
          record.id(),
          record.name(),
          categoryPath == null ? "" : categoryPath,
          factionIds,
          record.respawnDelayMs(),
          record.spriteId(),
          record.color(),
          width,
          height
      );
    }
  }

  record ChatMessagePacket(
      String channelId,
      String senderId,
      String senderName,
      String colorHex,
      String text,
      boolean showSpeechBubble
  ) implements Packet {}

  record ContainerStatePacket(
      String propId,
      String displayName,
      boolean allowDeposits,
      int capacity, List<InventorySlotStatePacket> slots
  ) implements Packet {}

  record ContainerClosedPacket(
      String propId
  ) implements Packet {}

  record InventorySlotStatePacket(
      int slotIndex,
      String itemId,
      String displayName,
      String type,
      String spriteId,
      int quantity,
      @Nullable EquipmentSlot equipmentSlot,
      @Nullable WeaponProfile weaponProfile,
      boolean equipped
  ) {
    public static InventorySlotStatePacket from(
        int slotIndex,
        ItemStack stack,
        boolean equipped
    ) {
      ItemDefinition item = stack.item();
      return new InventorySlotStatePacket(
          slotIndex,
          item.id(),
          item.displayName(),
          item.type().name(),
          item.spriteId(),
          stack.quantity(),
          item.equipmentSlot(),
          item.weaponProfile(),
          equipped
      );
    }
  }

  record ItemSummaryPacket(
      String id,
      String displayName,
      String spriteId
  ) {
    public static ItemSummaryPacket from(ItemDefinition item) {
      return new ItemSummaryPacket(item.id(), item.displayName(), item.spriteId());
    }
  }

  record InventoryStatePacket(
      int capacity,
      List<InventorySlotStatePacket> slots,
      Map<EquipmentSlot, InventorySlotStatePacket> equipped
  ) implements Packet {
    public static InventoryStatePacket from(Actor actor) {
      List<InventorySlotStatePacket> slotPackets = new ArrayList<>();
      List<ItemStack> rawSlots = actor.inventory.slotsSnapshot();
      for (int index = 0; index < rawSlots.size(); index++) {
        ItemStack stack = rawSlots.get(index);
        if (stack != null) {
          boolean isEquipped = actor.equipment.isInventorySlotEquipped(index);
          slotPackets.add(InventorySlotStatePacket.from(index, stack, isEquipped));
        }
      }

      Map<EquipmentSlot, InventorySlotStatePacket> equippedPackets = new EnumMap<>(EquipmentSlot.class);
      actor.equipment.snapshot().forEach((slot, stack) ->
          equippedPackets.put(slot, InventorySlotStatePacket.from(-1, stack, true))
      );

      return new InventoryStatePacket(actor.inventory.capacity(), slotPackets, equippedPackets);
    }
  }

  record JoinErrorPacket(String reason) implements Packet {}

  record GroundItemStatePacket(
      String id,
      String itemId,
      String displayName,
      String spriteId,
      int quantity,
      int x,
      int y
  ) {
    public static GroundItemStatePacket from(GroundItem groundItem) {
      return new GroundItemStatePacket(
          groundItem.id(),
          groundItem.stack().item().id(),
          groundItem.stack().item().displayName(),
          groundItem.stack().item().spriteId(),
          groundItem.stack().quantity(),
          Math.round(groundItem.x()),
          Math.round(groundItem.y())
      );
    }
  }

  record MapDataPacket(
      String mapId,
      int tileSize,
      WorldCoordinate worldCoordinate,
      Tile[][] tiles,
      List<ActorSpawn> spawns
  ) implements Packet {}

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

  record PropDefinitionsUpdatedPacket(
      List<PropDefinition> propDefinitions
  ) implements Packet {}

  record PropStatePacket(
      String id,
      String definitionId,
      String displayName,
      String spriteId,
      int x,
      int y,
      int renderWidth,
      int renderHeight,
      SpriteAnchor spriteAnchor,
      String promptLabel,
      @Nullable CollisionBoxPacket collisionBox
  ) {
    public record CollisionBoxPacket(int x, int y, int width, int height) {}

    public static PropStatePacket from(Prop prop) {
      PropDefinition definition = prop.definition();
      CollisionBoxPacket collisionBox = prop.walkingCollisionBounds()
          .map(bounds -> new CollisionBoxPacket(
              Math.round(bounds.x()),
              Math.round(bounds.y()),
              Math.round(bounds.width()),
              Math.round(bounds.height())
          ))
          .orElse(null);

      String promptLabel = Optional.ofNullable(prop.definition()
          .interactionProfile())
          .map(InteractionProfile::promptLabel)
          .orElse(null);

      return new PropStatePacket(
          prop.id(),
          definition.id(),
          definition.displayName(),
          prop.activeSpriteId(),
          Math.round(prop.x()),
          Math.round(prop.y()),
          definition.renderWidth(),
          definition.renderHeight(),
          definition.anchor(),
          promptLabel,
          collisionBox
      );
    }
  }

  record RecipeIngredientPacket(
      String itemId,
      String displayName,
      String spriteId,
      int quantity
  ) {}

  record RecipeSummaryPacket(
      String id,
      String displayName,
      @Nullable String requiredStationType,
      int requiredStationTier,
      List<RecipeIngredientPacket> ingredients,
      String outputItemId,
      String outputDisplayName,
      String outputSpriteId,
      int outputQuantity
  ) {
    public static RecipeSummaryPacket from(RecipeDefinition recipe, ItemRegistry itemRegistry) {
      List<RecipeIngredientPacket> ingredientPackets = recipe.ingredients().stream()
          .map(ing -> {
            ItemDefinition def = itemRegistry.findById(ing.itemId()).orElse(null);
            return new RecipeIngredientPacket(
                ing.itemId(),
                def != null ? def.displayName() : ing.itemId(),
                def != null ? def.spriteId() : ing.itemId(),
                ing.quantity()
            );
          })
          .toList();
      ItemDefinition outputDef = itemRegistry.findById(recipe.outputItemId()).orElse(null);
      return new RecipeSummaryPacket(
          recipe.id(),
          recipe.displayName(),
          recipe.requiredStationType(),
          recipe.requiredStationTier(),
          ingredientPackets,
          recipe.outputItemId(),
          outputDef != null ? outputDef.displayName() : recipe.outputItemId(),
          outputDef != null ? outputDef.spriteId() : recipe.outputItemId(),
          recipe.outputQuantity()
      );
    }
  }

  record RecipesUpdatedPacket(
      List<RecipeSummaryPacket> recipes
  ) implements Packet {}

  record SaveRecipeDefinitionInputPacket(
      RecipeDefinition recipe
  ) implements Packet {}

  record StationStatePacket(
      @Nullable String propId,
      @Nullable String stationType,
      int tier,
      @Nullable String displayName
  ) implements Packet {}

  record WelcomePacket(
      String id,
      List<ActorRecordSummaryPacket> actorTemplates,
      List<PropDefinition> propDefinitions,
      List<RecipeSummaryPacket> recipes,
      List<ItemSummaryPacket> itemCatalog
  ) implements Packet {}

  record WorldStatePacket(
      String mapId,
      List<ActorStatePacket> actors,
      List<ProjectileStatePacket> projectiles,
      List<GroundItemStatePacket> groundItems,
      List<PropStatePacket> props,
      List<GameEvent> events
  ) implements Packet {}

  @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
  @JsonSubTypes({
      @JsonSubTypes.Type(value = SlashEvent.class, name = "SLASH"),
      @JsonSubTypes.Type(value = BlockEvent.class, name = "BLOCK"),
      @JsonSubTypes.Type(value = DamageEvent.class, name = "DAMAGE"),
      @JsonSubTypes.Type(value = ParryEvent.class, name = "PARRY"),
      @JsonSubTypes.Type(value = TileUpdatedEvent.class, name = "TILE_UPDATED"),
      @JsonSubTypes.Type(value = MapSpawnsUpdatedEvent.class, name = "MAP_SPAWNS_UPDATED")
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

  record BlockEvent(
      String mapId,
      String defenderId,
      float x,
      float y
  ) implements GameEvent {}

  record DamageEvent(
      String mapId,
      String targetId,
      int amount,
      float x,
      float y
  ) implements GameEvent {}

  record ParryEvent(
      String mapId,
      String defenderId,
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

  record MapSpawnsUpdatedEvent(
      String mapId,
      List<ActorSpawn> spawns
  ) implements GameEvent {}

  // Client --> Server
  record AttackInputPacket(CardinalDirection direction) implements Packet {}

  record BlockInputPacket(boolean isBlocking) implements Packet {}

  record ChatInputPacket(String rawText) implements Packet {}

  record ClosePropSessionInputPacket() implements Packet {}

  record CraftItemInputPacket(
      String recipeId,
      @Nullable String stationPropId
  ) implements Packet {}

  record DropItemInputPacket(int inventorySlotIndex, int quantity) implements Packet {}

  record EquipItemInputPacket(int inventorySlotIndex) implements Packet {}

  record InteractInputPacket(@Nullable String targetPropId) implements Packet {}

  record JoinInputPacket(String playerName) implements Packet {}

  record MoveInputPacket(float dx, float dy) implements Packet {}

  record MoveInventoryItemInputPacket(int fromSlotIndex, int toSlotIndex,
                                      @Nullable Integer quantity) implements Packet {}

  record PickupItemInputPacket(String groundItemId) implements Packet {}

  record PlacePropInputPacket(
      String definitionId,
      float x,
      float y,
      @Nullable String customText
  ) implements Packet {}

  record RemovePropInputPacket(
      String propId
  ) implements Packet {}

  record SavePropDefinitionInputPacket(
      PropDefinition definition
  ) implements Packet {}

  record SelectTargetInputPacket(String targetActorId) implements Packet {}

  record SetTilePropertyInputPacket(
      int tileX,
      int tileY,
      @Nullable String spriteId,
      @Nullable String foregroundSpriteId,
      @Nullable Boolean blocksWalking,
      @Nullable Boolean blocksFlying
  ) implements Packet {}

  record SetTileSpawnInputPacket(
      int tileX,
      int tileY,
      @Nullable String templateId,
      @Nullable String nameOverride
  ) implements Packet {}

  record SetTileWarpInputPacket(
      int tileX,
      int tileY,
      String targetMapId,
      @Nullable WorldCoordinate worldCoordinate,
      int targetTileX,
      int targetTileY
  ) implements Packet {}

  record TransferContainerItemInputPacket(
      String propId,
      TransferDirection direction,
      int fromSlotIndex,
      @Nullable Integer toSlotIndex,
      @Nullable Integer quantity
  ) implements Packet {}

  record UnequipItemInputPacket(EquipmentSlot slot) implements Packet {}

  record UseItemInputPacket(int inventorySlotIndex) implements Packet {}

}
