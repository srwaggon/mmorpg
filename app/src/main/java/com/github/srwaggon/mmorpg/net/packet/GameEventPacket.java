package com.github.srwaggon.mmorpg.net.packet;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.github.srwaggon.mmorpg.simulation.combat.net.BlockEventPacket;
import com.github.srwaggon.mmorpg.simulation.combat.net.DamageEventPacket;
import com.github.srwaggon.mmorpg.simulation.combat.net.ParryEventPacket;
import com.github.srwaggon.mmorpg.simulation.combat.net.SlashEventPacket;
import com.github.srwaggon.mmorpg.world.map.net.MapSpawnsUpdatedEventPacket;
import com.github.srwaggon.mmorpg.world.map.tile.net.TileUpdatedEventPacket;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
@JsonSubTypes({
    @JsonSubTypes.Type(value = SlashEventPacket.class, name = "SLASH"),
    @JsonSubTypes.Type(value = BlockEventPacket.class, name = "BLOCK"),
    @JsonSubTypes.Type(value = DamageEventPacket.class, name = "DAMAGE"),
    @JsonSubTypes.Type(value = ParryEventPacket.class, name = "PARRY"),
    @JsonSubTypes.Type(value = TileUpdatedEventPacket.class, name = "TILE_UPDATED"),
    @JsonSubTypes.Type(value = MapSpawnsUpdatedEventPacket.class, name = "MAP_SPAWNS_UPDATED")
})
public
interface GameEventPacket {
  String mapId();
}
