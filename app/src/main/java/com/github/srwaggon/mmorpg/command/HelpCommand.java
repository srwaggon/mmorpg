package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class HelpCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "help",
      List.of("commands"),
      "Usage: /help [command]",
      "List available commands or show usage for a specific command."
  );

  private final Supplier<List<ChatCommand>> commandsSupplier;
  private final ChatService chatService;

  public HelpCommand(Supplier<List<ChatCommand>> commandsSupplier, ChatService chatService) {
    this.commandsSupplier = commandsSupplier;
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

    List<CommandMetadata> allMetadata = commandsSupplier.get().stream()
        .map(ChatCommand::metadata)
        .sorted(Comparator.comparing(CommandMetadata::primaryName))
        .toList();

    if (args.size() == 1) {
      String lookup = args.get(0).replaceFirst("^/+", "").toLowerCase();
      Optional<CommandMetadata> match = allMetadata.stream()
          .filter(meta -> meta.matches(lookup))
          .findFirst();

      if (match.isEmpty()) {
        chatService.sendSystemToActor(gameState, sender, "Unknown command '/" + lookup + "'. Type /help for a list.");
        return true;
      }

      CommandMetadata target = match.get();
      String aliasNote = target.aliases().isEmpty()
          ? ""
          : " (aliases: /" + String.join(", /", target.aliases()) + ")";
      chatService.sendSystemToActor(gameState, sender, target.usage() + " — " + target.description() + aliasNote);
      return true;
    }

    chatService.sendSystemToActor(gameState, sender, "Available commands (type /help <command> for details):");
    for (CommandMetadata meta : allMetadata) {
      chatService.sendSystemToActor(gameState, sender, "  /" + meta.primaryName() + " — " + meta.description());
    }
    return true;
  }
}
