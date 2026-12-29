package com.github.srwaggon.mmorpg.net;

import java.util.Collection;
import java.util.List;

public sealed interface OutboundDelivery {

  record PreSnapshotToPlayers(
      List<String> recipientActorIds,
      Packet packet
  ) implements OutboundDelivery {
    public PreSnapshotToPlayers {
      recipientActorIds = recipientActorIds == null ? List.of() : List.copyOf(recipientActorIds);
    }

    public static PreSnapshotToPlayers of(String recipientActorId, Packet packet) {
      return new PreSnapshotToPlayers(List.of(recipientActorId), packet);
    }
  }

  record InMapSnapshot(
      Packet.GameEvent event
  ) implements OutboundDelivery {}

  record ToPlayers(
      List<String> recipientActorIds,
      Packet packet
  ) implements OutboundDelivery {
    public ToPlayers {
      recipientActorIds = recipientActorIds == null ? List.of() : List.copyOf(recipientActorIds);
    }

    public static ToPlayers of(String recipientActorId, Packet packet) {
      return new ToPlayers(List.of(recipientActorId), packet);
    }

    public static ToPlayers of(Collection<String> recipientActorIds, Packet packet) {
      return new ToPlayers(List.copyOf(recipientActorIds), packet);
    }
  }

  record ToAllPlayers(
      Packet packet
  ) implements OutboundDelivery {}
}
