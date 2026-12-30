package com.github.srwaggon.mmorpg.actor.net;

import com.github.srwaggon.mmorpg.actor.ActorRecord;

import java.util.Set;

import jakarta.annotation.Nullable;

public record ActorRecordSummaryPacket(
    String id,
    String name,
    String categoryPath,
    Set<String> factions,
    long respawnDelayMs,
    @Nullable String spriteId,
    @Nullable String color,
    int renderWidth,
    int renderHeight
) {
  public static ActorRecordSummaryPacket from(ActorRecord record, String categoryPath) {
    Set<String> factionIds = record.factions() != null
        ? record.factions().factionIds()
        : Set.of();
    int width = Math.round(record.renderWidth() > 0f ? record.renderWidth() : record.width());
    int height = Math.round(record.renderHeight() > 0f ? record.renderHeight() : record.height());
    return new ActorRecordSummaryPacket(
        record.id(),
        record.name(),
        categoryPath == null ? "" : categoryPath,
        factionIds,
        record.respawnDelayMs(),
        record.spriteId(),
        record.color(),
        width,
        height
    );
  }
}
