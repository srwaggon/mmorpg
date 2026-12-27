package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ListItemsCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "items",
      "Usage: /items [filter]",
      "List registered item IDs, optionally filtered by keyword."
  );

  private final ItemRegistry itemRegistry;
  private final ChatService chatService;

  public ListItemsCommand(ItemRegistry itemRegistry, ChatService chatService) {
    this.itemRegistry = itemRegistry;
    this.chatService = chatService;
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

    if (args.size() > 1) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    String filter = args.isEmpty() ? "" : args.get(0).toLowerCase(Locale.ROOT);
    List<ItemDefinition> matchingItems = itemRegistry.allItems().stream()
        .filter(item -> filter.isEmpty()
            || item.id().toLowerCase(Locale.ROOT).contains(filter)
            || item.displayName().toLowerCase(Locale.ROOT).contains(filter))
        .sorted(Comparator.comparing(ItemDefinition::id))
        .toList();

    if (matchingItems.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, "No items found matching '" + filter + "'.");
      return true;
    }

    String formattedIds = matchingItems.stream()
        .map(item -> item.id() + " (" + item.displayName() + ")")
        .collect(Collectors.joining(", "));

    String header = filter.isEmpty()
        ? "Items (" + matchingItems.size() + "): "
        : "Items matching '" + filter + "' (" + matchingItems.size() + "): ";
    chatService.sendSystemToActor(gameState, sender, header + formattedIds);
    return true;
  }
}
