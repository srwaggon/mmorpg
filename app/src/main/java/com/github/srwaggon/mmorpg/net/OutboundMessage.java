package com.github.srwaggon.mmorpg.net;

import com.github.srwaggon.mmorpg.net.packet.GameEventPacket;
import com.github.srwaggon.mmorpg.net.packet.Packet;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public record OutboundMessage(
    Audience audience,
    DeliveryStage stage,
    Payload payload
) {

  public OutboundMessage {
    Objects.requireNonNull(audience, "audience must not be null");
    Objects.requireNonNull(stage, "stage must not be null");
    Objects.requireNonNull(payload, "payload must not be null");
  }

  public sealed interface Audience {
    record Direct(List<String> playerIds) implements Audience {
      public Direct {
        playerIds = playerIds == null ? List.of() : List.copyOf(playerIds);
      }
    }

    record MapScope(String mapId) implements Audience {
      public MapScope {
        Objects.requireNonNull(mapId, "mapId must not be null");
      }
    }

    record Global() implements Audience {}
  }

  public enum DeliveryStage {
    BEFORE_SNAPSHOT,
    IN_SNAPSHOT,
    AFTER_SNAPSHOT
  }

  public sealed interface Payload {
    record Standalone(Packet packet) implements Payload {
      public Standalone {
        Objects.requireNonNull(packet, "packet must not be null");
      }
    }

    record SnapshotEvent(GameEventPacket event) implements Payload {
      public SnapshotEvent {
        Objects.requireNonNull(event, "event must not be null");
      }
    }
  }

  public static OutboundMessage beforeSnapshotToPlayer(String playerId, Packet packet) {
    return new OutboundMessage(
        new Audience.Direct(List.of(playerId)),
        DeliveryStage.BEFORE_SNAPSHOT,
        new Payload.Standalone(packet)
    );
  }

  public static OutboundMessage inMapSnapshot(GameEventPacket event) {
    return new OutboundMessage(
        new Audience.MapScope(event.mapId()),
        DeliveryStage.IN_SNAPSHOT,
        new Payload.SnapshotEvent(event)
    );
  }

  public static OutboundMessage toPlayer(String playerId, Packet packet) {
    return new OutboundMessage(
        new Audience.Direct(List.of(playerId)),
        DeliveryStage.AFTER_SNAPSHOT,
        new Payload.Standalone(packet)
    );
  }

  public static OutboundMessage toPlayers(Collection<String> playerIds, Packet packet) {
    return new OutboundMessage(
        new Audience.Direct(List.copyOf(playerIds)),
        DeliveryStage.AFTER_SNAPSHOT,
        new Payload.Standalone(packet)
    );
  }

  public static OutboundMessage toMap(String mapId, Packet packet) {
    return new OutboundMessage(
        new Audience.MapScope(mapId),
        DeliveryStage.AFTER_SNAPSHOT,
        new Payload.Standalone(packet)
    );
  }

  public static OutboundMessage toAll(Packet packet) {
    return new OutboundMessage(
        new Audience.Global(),
        DeliveryStage.AFTER_SNAPSHOT,
        new Payload.Standalone(packet)
    );
  }
}
