package com.github.srwaggon.mmorpg.net.packet;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.github.srwaggon.mmorpg.ability.net.CastAbilityInputPacket;
import com.github.srwaggon.mmorpg.chat.net.ChatInputPacket;
import com.github.srwaggon.mmorpg.chat.net.ChatMessagePacket;
import com.github.srwaggon.mmorpg.crafting.net.CraftItemInputPacket;
import com.github.srwaggon.mmorpg.crafting.net.RecipesUpdatedPacket;
import com.github.srwaggon.mmorpg.crafting.net.SaveRecipeDefinitionInputPacket;
import com.github.srwaggon.mmorpg.item.equipment.net.EquipItemInputPacket;
import com.github.srwaggon.mmorpg.item.equipment.net.UnequipItemInputPacket;
import com.github.srwaggon.mmorpg.item.inventory.net.InventoryStatePacket;
import com.github.srwaggon.mmorpg.item.inventory.net.MoveInventoryItemInputPacket;
import com.github.srwaggon.mmorpg.item.net.DropItemInputPacket;
import com.github.srwaggon.mmorpg.item.net.PickupItemInputPacket;
import com.github.srwaggon.mmorpg.item.net.UseItemInputPacket;
import com.github.srwaggon.mmorpg.net.session.JoinErrorPacket;
import com.github.srwaggon.mmorpg.net.session.JoinInputPacket;
import com.github.srwaggon.mmorpg.net.session.WelcomePacket;
import com.github.srwaggon.mmorpg.prop.container.net.ContainerClosedPacket;
import com.github.srwaggon.mmorpg.prop.container.net.ContainerStatePacket;
import com.github.srwaggon.mmorpg.prop.container.net.TransferContainerItemInputPacket;
import com.github.srwaggon.mmorpg.prop.interaction.net.ClosePropSessionInputPacket;
import com.github.srwaggon.mmorpg.prop.interaction.net.InteractInputPacket;
import com.github.srwaggon.mmorpg.prop.net.DeletePropDefinitionInputPacket;
import com.github.srwaggon.mmorpg.prop.net.PlacePropInputPacket;
import com.github.srwaggon.mmorpg.prop.net.PropDefinitionsUpdatedPacket;
import com.github.srwaggon.mmorpg.prop.net.RemovePropInputPacket;
import com.github.srwaggon.mmorpg.prop.net.SavePropDefinitionInputPacket;
import com.github.srwaggon.mmorpg.prop.net.SetPropAutoRelockInputPacket;
import com.github.srwaggon.mmorpg.prop.station.net.StationStatePacket;
import com.github.srwaggon.mmorpg.simulation.combat.net.AttackInputPacket;
import com.github.srwaggon.mmorpg.simulation.combat.net.BlockInputPacket;
import com.github.srwaggon.mmorpg.simulation.combat.net.SelectTargetInputPacket;
import com.github.srwaggon.mmorpg.simulation.movement.net.MoveInputPacket;
import com.github.srwaggon.mmorpg.world.map.net.MapDataPacket;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTilePropertyInputPacket;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTileSpawnInputPacket;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTileWarpInputPacket;
import com.github.srwaggon.mmorpg.world.net.WorldStatePacket;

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
    @JsonSubTypes.Type(value = CastAbilityInputPacket.class, name = "CAST_ABILITY"),
    @JsonSubTypes.Type(value = ChatInputPacket.class, name = "CHAT"),
    @JsonSubTypes.Type(value = ClosePropSessionInputPacket.class, name = "CLOSE_PROP_SESSION"),
    @JsonSubTypes.Type(value = CraftItemInputPacket.class, name = "CRAFT_ITEM"),
    @JsonSubTypes.Type(value = DeletePropDefinitionInputPacket.class, name = "DELETE_PROP_DEFINITION"),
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
    @JsonSubTypes.Type(value = SetPropAutoRelockInputPacket.class, name = "SET_PROP_AUTO_RELOCK"),
    @JsonSubTypes.Type(value = SetTilePropertyInputPacket.class, name = "SET_TILE_PROPERTIES"),
    @JsonSubTypes.Type(value = SetTileSpawnInputPacket.class, name = "SET_TILE_SPAWN"),
    @JsonSubTypes.Type(value = SetTileWarpInputPacket.class, name = "SET_TILE_WARP"),
    @JsonSubTypes.Type(value = UnequipItemInputPacket.class, name = "UNEQUIP_ITEM"),
    @JsonSubTypes.Type(value = UseItemInputPacket.class, name = "USE_ITEM"),
    @JsonSubTypes.Type(value = TransferContainerItemInputPacket.class, name = "TRANSFER_CONTAINER_ITEM"),
})
public interface Packet {

}
