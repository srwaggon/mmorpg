package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.ability.AbilityDefinition;
import com.github.srwaggon.mmorpg.ability.AbilityRegistry;
import com.github.srwaggon.mmorpg.chat.ChatService;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ListAbilitiesCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "abilities",
      "Usage: /abilities [filter]",
      "List available ability IDs."
  );

  private final AbilityRegistry abilityRegistry;
  private final ChatService chatService;

  public ListAbilitiesCommand(AbilityRegistry abilityRegistry, ChatService chatService) {
    this.abilityRegistry = abilityRegistry;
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

    List<AbilityDefinition> matches = abilityRegistry.allDefinitions().stream()
        .filter(ability -> filter.isEmpty()
            || ability.id().toLowerCase(Locale.ROOT).contains(filter)
            || ability.displayName().toLowerCase(Locale.ROOT).contains(filter))
        .toList();

    if (matches.isEmpty()) {
      chatService.sendSystemToActor(invocation.gameState(), invocation.sender(), "No matching abilities found.");
      return true;
    }

    String summary = matches.stream()
        .map(ability -> ability.id() + " (" + ability.displayName() + ")")
        .collect(Collectors.joining(", "));
    chatService.sendSystemToActor(invocation.gameState(), invocation.sender(), "Abilities: " + summary);
    return true;
  }
}
