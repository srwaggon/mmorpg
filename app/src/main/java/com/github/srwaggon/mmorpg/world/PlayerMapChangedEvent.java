package com.github.srwaggon.mmorpg.world;

public record PlayerMapChangedEvent(String playerId, TileMap destinationMap) {}
