package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;
import com.github.srwaggon.mmorpg.crafting.RecipeDefinitionEditorService;
import com.github.srwaggon.mmorpg.crafting.net.SaveRecipeDefinitionInputPacket;
import com.github.srwaggon.mmorpg.world.prop.net.PlacePropInputPacket;
import com.github.srwaggon.mmorpg.world.prop.net.RemovePropInputPacket;
import com.github.srwaggon.mmorpg.world.prop.net.SavePropDefinitionInputPacket;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.prop.PropDefinitionEditorService;
import com.github.srwaggon.mmorpg.world.map.tile.net.SetTilePropertyInputPacket;

import com.github.srwaggon.mmorpg.world.map.tile.net.SetTileSpawnInputPacket;

import com.github.srwaggon.mmorpg.world.map.tile.net.SetTileWarpInputPacket;

public final class MapEditorPacketHandlers {

  private MapEditorPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      MapEditorService mapEditorService,
      PropDefinitionEditorService propDefinitionEditorService,
      RecipeDefinitionEditorService recipeDefinitionEditorService
  ) {
    builder
        .register(SetTilePropertyInputPacket.class, invocation -> {
          mapEditorService.setTileProperties(
              invocation.gameState(),
              invocation.actor().mapId,
              invocation.packet().tileX(),
              invocation.packet().tileY(),
              invocation.packet().spriteId(),
              invocation.packet().foregroundSpriteId(),
              invocation.packet().blocksWalking(),
              invocation.packet().blocksFlying()
          );
        })
        .register(SetTileSpawnInputPacket.class, invocation -> {
          invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
              mapEditorService.setTileSpawn(
                  invocation.gameState(),
                  tileMap,
                  invocation.packet().tileX(),
                  invocation.packet().tileY(),
                  invocation.packet().templateId(),
                  invocation.packet().nameOverride()
              )
          );
        })
        .register(SetTileWarpInputPacket.class, invocation -> {
          invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
              mapEditorService.setTileWarp(
                  invocation.gameState(),
                  tileMap,
                  invocation.packet().tileX(),
                  invocation.packet().tileY(),
                  invocation.packet().targetMapId(),
                  invocation.packet().worldCoordinate(),
                  invocation.packet().targetTileX(),
                  invocation.packet().targetTileY()
              )
          );
        })
        .register(PlacePropInputPacket.class, invocation ->
            invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
                mapEditorService.placeProp(
                    tileMap,
                    invocation.packet().definitionId(),
                    invocation.packet().x(),
                    invocation.packet().y(),
                    invocation.packet().customText()
                )
            )
        )
        .register(RemovePropInputPacket.class, invocation ->
            invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
                mapEditorService.removeProp(
                    tileMap,
                    invocation.packet().propId()
                )
            )
        )
        .register(SavePropDefinitionInputPacket.class, invocation ->
            propDefinitionEditorService.saveDefinition(
                invocation.gameState(),
                invocation.packet().definition()
            )
        )
        .register(SaveRecipeDefinitionInputPacket.class, invocation ->
            recipeDefinitionEditorService.saveRecipe(
                invocation.gameState(),
                invocation.actor(),
                invocation.packet().recipe()
            )
        )
    ;
  }
}
