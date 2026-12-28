package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.world.prop.Prop;
import org.jspecify.annotations.Nullable;

public sealed interface PropSessionEvent {
  String recipientActorId();

  record ContainerUpdated(String recipientActorId, Prop prop) implements PropSessionEvent {}

  record ContainerClosed(String recipientActorId, String propId) implements PropSessionEvent {}

  record StationChanged(
      String recipientActorId,
      @Nullable String propId,
      @Nullable String stationType,
      int tier,
      @Nullable String displayName
  ) implements PropSessionEvent {}
}
