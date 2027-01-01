package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.prop.PropDefinition;
import com.github.srwaggon.mmorpg.prop.PropRegistry;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ListPropsCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "props",
      "Usage: /props [filter]",
      "List available prop definition IDs."
  );

  private final PropRegistry propRegistry;
  private final ChatService chatService;

  public ListPropsCommand(PropRegistry propRegistry, ChatService chatService) {
    this.propRegistry = propRegistry;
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

    String filter = invocation.arguments().isEmpty()
        ? ""
        : invocation.arguments().get(0).toLowerCase(Locale.ROOT);

    List<PropDefinition> matches = propRegistry.allDefinitions().stream()
        .filter(prop -> filter.isEmpty()
            || prop.id().toLowerCase(Locale.ROOT).contains(filter)
            || prop.displayName().toLowerCase(Locale.ROOT).contains(filter))
        .toList();

    if (matches.isEmpty()) {
      chatService.sendSystemToActor(invocation.gameState(), invocation.sender(), "No matching props found.");
      return true;
    }

    String summary = matches.stream()
        .map(prop -> prop.id() + " (" + prop.displayName() + ")")
        .collect(Collectors.joining(", "));
    chatService.sendSystemToActor(invocation.gameState(), invocation.sender(), "Props: " + summary);
    return true;
  }
}
