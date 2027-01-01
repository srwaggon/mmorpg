package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Arrays;
import java.util.List;

public class CommandChain {
  private final List<ChatCommand> commands;
  private final ChatService chatService;

  public CommandChain(ChatService chatService, List<ChatCommand> commands) {
    this.commands = List.copyOf(commands);
    this.chatService = chatService;
  }

  public boolean tryDispatch(GameState gameState, Actor sender, String rawText) {
    if (rawText == null) {
      return false;
    }
    String trimmed = rawText.trim();
    if (!trimmed.startsWith("/") || chatService.isChannelCommand(trimmed)) {
      return false;
    }

    chatService.sendSystemToActor(gameState, sender, "> " + trimmed);

    String[] tokens = trimmed.substring(1).split("\\s+");
    String commandName = tokens[0].toLowerCase();
    List<String> arguments = tokens.length > 1
        ? Arrays.asList(tokens).subList(1, tokens.length)
        : List.of();

    CommandInvocation invocation = new CommandInvocation(gameState, sender, commandName, arguments);
    for (ChatCommand command : commands) {
      if (command.tryExecute(invocation)) {
        return true;
      }
    }
    chatService.sendSystemToActor(gameState, sender, "Unknown command '/" + commandName + "'. Type /help for a list.");
    return true;
  }
}
