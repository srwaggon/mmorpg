package com.github.srwaggon.mmorpg.actor.controller;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.actor.controller.packet.PacketDispatcher;
import com.github.srwaggon.mmorpg.net.Packet;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class SocketInputController implements ActorController {

  private final Queue<Packet> incomingPackets = new ConcurrentLinkedQueue<>();
  private final PacketDispatcher packetDispatcher;

  public SocketInputController(PacketDispatcher packetDispatcher) {
    this.packetDispatcher = Objects.requireNonNull(packetDispatcher, "packetDispatcher must not be null");
  }

  public void enqueue(Packet packet) {
    incomingPackets.add(packet);
  }

  @Override
  public void update(GameState gameState, Actor actor, long nowMs) {
    Packet packet;
    while ((packet = incomingPackets.poll()) != null) {
      packetDispatcher.dispatch(gameState, actor, packet, nowMs);
    }
  }
}
