package com.github.srwaggon.mmorpg.world.map;

import com.github.srwaggon.mmorpg.world.map.tile.TileMap;

public record PlayerMapChangedEvent(String playerId, TileMap destinationMap) {}
