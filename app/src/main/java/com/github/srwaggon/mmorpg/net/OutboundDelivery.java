package com.github.srwaggon.mmorpg.net;

import java.util.Collection;
import java.util.List;

public sealed interface OutboundDelivery {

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

  record ToMapSnapshot(
      Packet.GameEvent event
  ) implements OutboundDelivery {}

  record ToAllPlayers(
      Packet packet
  ) implements OutboundDelivery {}
}
