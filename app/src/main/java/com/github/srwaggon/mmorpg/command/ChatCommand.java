package com.github.srwaggon.mmorpg.command;

@FunctionalInterface
public interface ChatCommand {
  boolean tryExecute(CommandInvocation commandInvocation);
}
