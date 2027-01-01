package com.github.srwaggon.mmorpg.actor.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.effect.net.ActiveStatusEffectPacket;
import com.github.srwaggon.mmorpg.net.packet.Packet;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.SpriteAnchor;

import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Set;

import jakarta.annotation.Nullable;

public record ActorStatePacket(
    String id,
    String name,
    String color,
    Set<String> factions,
    int x,
    int y,
    int width,
    int height,
    String spriteId,
    @Nullable String shieldSpriteId,
    int renderWidth,
    int renderHeight,
    SpriteAnchor spriteAnchor,
    CardinalDirection facing,
    int hitPoints,
    int hitPointsMaximum,
    boolean isAlive,
    String targetActorId,
    boolean isMoving,
    boolean isBlocking,
    List<ActiveStatusEffectPacket> statusEffects
) implements Packet {
  public static ActorStatePacket from(Actor actor, long nowMs) {

    return new ActorStatePacket(
        actor.id,
        actor.name,
        actor.color,
        actor.factions.factionIds(),
        Math.round(actor.x),
        Math.round(actor.y),
        Math.round(actor.width),
        Math.round(actor.height),
        actor.spriteId,
        actor.resolveBlockingSpriteId(),
        Math.round(actor.renderWidth),
        Math.round(actor.renderHeight),
        actor.spriteAnchor,
        actor.facing,
        actor.hitPoints,
        actor.hitPointsMaximum,
        actor.isAlive(),
        actor.targetActorId,
        actor.isMoving(),
        actor.isBlocking(),
        activeStatusEffectPackets(actor, nowMs)
    );
  }

  private static @NonNull List<ActiveStatusEffectPacket> activeStatusEffectPackets(Actor actor, long nowMs) {
    return actor.activeEffects().all().stream()
        .map(activeStatusEffect ->
            ActiveStatusEffectPacket.from(activeStatusEffect, nowMs))
        .toList();
  }

}
