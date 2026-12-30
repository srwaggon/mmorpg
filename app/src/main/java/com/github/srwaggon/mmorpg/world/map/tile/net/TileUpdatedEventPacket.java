package com.github.srwaggon.mmorpg.world.map.tile.net;

import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;

public record TileUpdatedEventPacket(
    String mapId,
    int tileX,
    int tileY,
    Tile tile
) implements GameEventPacket {}
