package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.effect.StatusEffectDefinition;
import com.github.srwaggon.mmorpg.effect.StatusEffectRegistry;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ListStatusEffectsCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "statuses",
      "Usage: /statuses [filter]",
      "List available status effect IDs."
  );

  private final StatusEffectRegistry statusEffectRegistry;
  private final ChatService chatService;

  public ListStatusEffectsCommand(
      StatusEffectRegistry statusEffectRegistry,
      ChatService chatService
  ) {
    this.statusEffectRegistry = statusEffectRegistry;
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

    List<StatusEffectDefinition> matches = statusEffectRegistry.allDefinitions().stream()
        .filter(status -> filter.isEmpty()
            || status.id().toLowerCase(Locale.ROOT).contains(filter)
            || status.displayName().toLowerCase(Locale.ROOT).contains(filter))
        .toList();

    if (matches.isEmpty()) {
      chatService.sendSystemToActor(invocation.gameState(), invocation.sender(), "No matching status effects found.");
      return true;
    }

    String summary = matches.stream()
        .map(status -> status.id() + " (" + status.displayName() + ")")
        .collect(Collectors.joining(", "));
    chatService.sendSystemToActor(invocation.gameState(), invocation.sender(), "Status effects: " + summary);
    return true;
  }
}
