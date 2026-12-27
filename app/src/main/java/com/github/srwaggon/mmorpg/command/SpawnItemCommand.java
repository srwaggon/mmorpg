package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

public class SpawnItemCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "spawnitem",
      "Usage: /spawnitem <itemId> [quantity]",
      "Spawn ground item stacks beneath your current location."
  );

  private final ItemRegistry itemRegistry;
  private final ChatService chatService;
  private final Clock clock;

  public SpawnItemCommand(ItemRegistry itemRegistry, ChatService chatService, Clock clock) {
    this.itemRegistry = itemRegistry;
    this.chatService = chatService;
    this.clock = clock;
  }

  @Override
  public CommandMetadata metadata() {
    return METADATA;
  }

  @Override
  public boolean tryExecute(CommandInvocation invocation) {
    if (!METADATA.matches(invocation.commandName())) {
      return false;
    }

    GameState gameState = invocation.gameState();
    Actor sender = invocation.sender();
    List<String> args = invocation.arguments();

    if (args.isEmpty() || args.size() > 2) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    String itemId = args.get(0);
    Optional<ItemDefinition> itemOptional = itemRegistry.findById(itemId);
    if (itemOptional.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, "Unknown item '" + itemId + "'.");
      return true;
    }

    int quantity = 1;
    if (args.size() == 2) {
      quantity = ItemCommandSupport.parsePositiveQuantity(args.get(1));
      if (quantity < 1) {
        chatService.sendSystemToActor(gameState, sender, "Quantity must be a positive integer.");
        return true;
      }
    }

    if (sender.mapId == null) {
      return true;
    }

    ItemDefinition item = itemOptional.get();
    ItemCommandSupport.spawnGroundStacksBeneath(gameState, sender, item, quantity, clock.millis());
    chatService.sendSystemToActor(
        gameState,
        sender,
        "Spawned " + quantity + "x " + item.displayName() + " beneath you."
    );
    return true;
  }
}
