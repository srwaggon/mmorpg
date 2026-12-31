package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.crafting.RecipeDefinitionEditorService;
import com.github.srwaggon.mmorpg.crafting.net.SaveRecipeDefinitionInputPacket;
import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTilePropertyInputPacket;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTileSpawnInputPacket;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTileWarpInputPacket;
import com.github.srwaggon.mmorpg.world.prop.PropDefinitionEditorService;
import com.github.srwaggon.mmorpg.world.prop.net.PlacePropInputPacket;
import com.github.srwaggon.mmorpg.world.prop.net.PlacePropInputPacketHandler;
import com.github.srwaggon.mmorpg.world.prop.net.RemovePropInputPacket;
import com.github.srwaggon.mmorpg.world.prop.net.SavePropDefinitionInputPacket;

public final class MapEditorPacketHandlers {

  private MapEditorPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      MapEditorService mapEditorService,
      PropDefinitionEditorService propDefinitionEditorService,
      RecipeDefinitionEditorService recipeDefinitionEditorService
  ) {
    builder
        .register(SetTilePropertyInputPacket.class, new SetTilePropertyInputPacketHandler(mapEditorService))
        .register(SetTileSpawnInputPacket.class, new SetTileSpawnInputPacketHandler(mapEditorService))
        .register(SetTileWarpInputPacket.class, new SetTileWarpInputPacketHandler(mapEditorService))
        .register(PlacePropInputPacket.class, new PlacePropInputPacketHandler(mapEditorService))
        .register(RemovePropInputPacket.class, new RemovePropInputPacketHandler(mapEditorService))
        .register(SavePropDefinitionInputPacket.class, new SavePropDefinitionInputPacketHandler(mapEditorService, propDefinitionEditorService))
        .register(SaveRecipeDefinitionInputPacket.class, new SaveRecipeDefinitionInputPacketHandler(mapEditorService, recipeDefinitionEditorService));
    ;
  }
}
