package com.github.srwaggon.mmorpg.net.packet;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Optional;

public class PacketCodec {

  private static final ObjectMapper mapper = new ObjectMapper();

  public Optional<Packet> decode(String json) {
    try {
      return Optional.of(mapper.readValue(json, Packet.class));
    } catch (Exception e) {
      System.err.println("Failed to decode packet: " + e.getMessage());
      return Optional.empty();
    }
  }

  public Optional<String> encode(Packet packet) {
    try {
      return Optional.of(mapper.writeValueAsString(packet));
    } catch (Exception e) {
      e.printStackTrace();
      return Optional.empty();
    }
  }
}
