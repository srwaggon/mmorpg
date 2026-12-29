package com.github.srwaggon.mmorpg.crafting;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Objects;

public class RecipeDefinitionEditorService {

  private final Repository<RecipeDefinition, String> recipeRepository;
  private final RecipeRegistry recipeRegistry;
  private final ItemRegistry itemRegistry;
  private final ChatService chatService;

  public RecipeDefinitionEditorService(
      Repository<RecipeDefinition, String> recipeRepository,
      RecipeRegistry recipeRegistry,
      ItemRegistry itemRegistry,
      ChatService chatService
  ) {
    this.recipeRepository = Objects.requireNonNull(recipeRepository);
    this.recipeRegistry = Objects.requireNonNull(recipeRegistry);
    this.itemRegistry = Objects.requireNonNull(itemRegistry);
    this.chatService = Objects.requireNonNull(chatService);
  }

  public void saveRecipe(GameState gameState, Actor actor, RecipeDefinition recipe) {
    if (recipe == null) {
      return;
    }

    if (itemRegistry.findById(recipe.outputItemId()).isEmpty()) {
      chatService.sendSystemToActor(
          gameState,
          actor,
          "Unknown output item ID: " + recipe.outputItemId()
      );
      return;
    }

    for (RecipeIngredient ingredient : recipe.ingredients()) {
      if (itemRegistry.findById(ingredient.itemId()).isEmpty()) {
        chatService.sendSystemToActor(
            gameState,
            actor,
            "Unknown ingredient item ID: " + ingredient.itemId()
        );
        return;
      }
    }

    RecipeDefinition saved = recipeRepository.save(recipe);
    recipeRegistry.register(saved);

    gameState.emitRecipesUpdated(new RecipesUpdatedEvent(recipeRegistry.allRecipes()));
    chatService.sendSystemToActor(
        gameState,
        actor,
        "Saved recipe: " + saved.displayName() + " (" + saved.id() + ")"
    );
  }
}
