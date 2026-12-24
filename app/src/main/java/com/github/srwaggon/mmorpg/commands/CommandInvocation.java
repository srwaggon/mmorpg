package com.github.srwaggon.mmorpg.commands;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.List;

public record CommandInvocation(
    GameState gameState,
    Actor sender,
    String commandName,
    List<String> arguments
) {}
