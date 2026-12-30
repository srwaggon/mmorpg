package com.github.srwaggon.mmorpg.world.map.net;

import com.github.srwaggon.mmorpg.crafting.RecipeDefinitionEditorService;
import com.github.srwaggon.mmorpg.crafting.net.SaveRecipeDefinitionInputPacket;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;

public record SaveRecipeDefinitionInputPacketHandler(
    MapEditorService mapEditorService,
    RecipeDefinitionEditorService recipeDefinitionEditorService
) implements PacketHandler<SaveRecipeDefinitionInputPacket> {
  @Override
  public void handle(PacketInvocation<SaveRecipeDefinitionInputPacket> invocation) {

    recipeDefinitionEditorService.saveRecipe(
        invocation.gameState(),
        invocation.actor(),
        invocation.packet().recipe()
    );
  }
}
