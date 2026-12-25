package com.github.srwaggon.mmorpg.world.map;

public record PlayerMapChangedEvent(String playerId, TileMap destinationMap) {}
