package com.github.srwaggon.mmorpg.commands;

@FunctionalInterface
public interface ChatCommand {
  boolean tryExecute(CommandInvocation commandInvocation);
}
