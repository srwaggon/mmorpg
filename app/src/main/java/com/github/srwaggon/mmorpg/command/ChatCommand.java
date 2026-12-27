package com.github.srwaggon.mmorpg.command;

public interface ChatCommand {

  CommandMetadata metadata();

  boolean tryExecute(CommandInvocation invocation);
}
