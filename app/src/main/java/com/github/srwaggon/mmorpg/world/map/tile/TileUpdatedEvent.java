package com.github.srwaggon.mmorpg.world.map.tile;

import com.github.srwaggon.mmorpg.world.GameEvent;

public record TileUpdatedEvent(
    String mapId,
    int tileX,
    int tileY,
    Tile tile
) implements GameEvent {}
