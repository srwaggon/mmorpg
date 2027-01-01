package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.ActorRecord;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.persistence.Repository;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ListActorsCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "actors",
      "Usage: /actors [filter]",
      "List available actor template IDs."
  );

  private final Repository<ActorRecord, String> actorRepository;
  private final ChatService chatService;

  public ListActorsCommand(
      Repository<ActorRecord, String> actorRepository,
      ChatService chatService
  ) {
    this.actorRepository = actorRepository;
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

    List<ActorRecord> matches = actorRepository.findAll().stream()
        .filter(actor -> filter.isEmpty()
            || actor.id().toLowerCase(Locale.ROOT).contains(filter)
            || actor.name().toLowerCase(Locale.ROOT).contains(filter))
        .toList();

    if (matches.isEmpty()) {
      chatService.sendSystemToActor(invocation.gameState(), invocation.sender(), "No matching actor templates found.");
      return true;
    }

    String summary = matches.stream()
        .map(actor -> actor.id() + " (" + actor.name() + ")")
        .collect(Collectors.joining(", "));
    chatService.sendSystemToActor(invocation.gameState(), invocation.sender(), "Actors: " + summary);
    return true;
  }
}
