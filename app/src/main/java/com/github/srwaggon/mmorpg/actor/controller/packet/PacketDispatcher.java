package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class PacketDispatcher {

  private final Map<Class<? extends Packet>, PacketHandler<? extends Packet>> handlersByType;

  private PacketDispatcher(Map<Class<? extends Packet>, PacketHandler<? extends Packet>> handlersByType) {
    this.handlersByType = Map.copyOf(handlersByType);
  }

  public static Builder builder() {
    return new Builder();
  }

  public <P extends Packet> boolean dispatch(GameState gameState, Actor actor, P packet, long nowMs) {
    if (packet == null) {
      return false;
    }
    @SuppressWarnings("unchecked")
    PacketHandler<P> handler = (PacketHandler<P>) handlersByType.get(packet.getClass());
    if (handler == null) {
      return false;
    }
    handler.handle(new PacketInvocation<>(gameState, actor, packet, nowMs));
    return true;
  }

  public static final class Builder {
    private final Map<Class<? extends Packet>, PacketHandler<? extends Packet>> handlers = new HashMap<>();

    public <P extends Packet> Builder register(Class<P> packetType, PacketHandler<P> handler) {
      Objects.requireNonNull(packetType, "packetType must not be null");
      Objects.requireNonNull(handler, "handler must not be null");
      if (handlers.putIfAbsent(packetType, handler) != null) {
        throw new IllegalStateException("Duplicate handler registered for " + packetType.getSimpleName());
      }
      return this;
    }

    public PacketDispatcher build() {
      return new PacketDispatcher(handlers);
    }
  }
}
