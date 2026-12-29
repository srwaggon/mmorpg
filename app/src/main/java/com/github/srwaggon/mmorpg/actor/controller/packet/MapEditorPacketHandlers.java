package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.crafting.RecipeDefinitionEditorService;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.prop.PropDefinitionEditorService;

import static com.github.srwaggon.mmorpg.net.Packet.SetTilePropertyInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTileSpawnInputPacket;
import static com.github.srwaggon.mmorpg.net.Packet.SetTileWarpInputPacket;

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
        .register(Packet.PlacePropInputPacket.class, invocation ->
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
        .register(Packet.RemovePropInputPacket.class, invocation ->
            invocation.gameState().getMap(invocation.actor().mapId).ifPresent(tileMap ->
                mapEditorService.removeProp(
                    tileMap,
                    invocation.packet().propId()
                )
            )
        )
        .register(Packet.SavePropDefinitionInputPacket.class, invocation ->
            propDefinitionEditorService.saveDefinition(
                invocation.gameState(),
                invocation.packet().definition()
            )
        )
        .register(Packet.SaveRecipeDefinitionInputPacket.class, invocation ->
            recipeDefinitionEditorService.saveRecipe(
                invocation.gameState(),
                invocation.actor(),
                invocation.packet().recipe()
            )
        )
    ;
  }
}
