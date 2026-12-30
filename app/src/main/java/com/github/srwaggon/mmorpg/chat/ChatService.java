package com.github.srwaggon.mmorpg.chat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.net.ChatMessagePacket;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class ChatService {
  private static final int MAX_MESSAGE_LENGTH = 200;

  private final List<ChatChannel> channels;
  private final ChatChannel defaultChannel;
  private final ChatChannel systemChannel;

  public ChatService(
      Collection<ChatChannel> channelDefinitions
  ) {
    this.channels = channelDefinitions.stream()
        .sorted(Comparator.comparingInt((ChatChannel def) ->
            def.commandPrefix() == null ? 0 : def.commandPrefix().length()).reversed())
        .toList();

    this.defaultChannel = findById("SAY");
    this.systemChannel = findById("SYSTEM");
  }

  public void speak(GameState gameState, Actor speaker, String rawInput) {
    if (rawInput == null || rawInput.isBlank()) {
      return;
    }

    String trimmed = rawInput.trim();
    ChatChannel channel = resolveChannel(trimmed);
    String body = stripPrefix(trimmed, channel);
    if (body.isBlank()) {
      return;
    }

    String sanitized = body.length() > MAX_MESSAGE_LENGTH
        ? body.substring(0, MAX_MESSAGE_LENGTH)
        : body;

    var packet = new ChatMessagePacket(
        channel.id(),
        speaker.id,
        speaker.name,
        channel.colorHex(),
        sanitized,
        channel.showSpeechBubble()
    );

    Set<String> recipientIds = resolveListeners(gameState, speaker, channel).stream()
        .map(actor -> actor.id)
        .collect(Collectors.toSet());

    gameState.emit(new ChatDeliveredEvent(recipientIds, packet));
  }

  public void sendSystemToActor(GameState gameState, Actor recipient, String text) {
    if (recipient == null || text == null || text.isBlank()) {
      return;
    }
    String colorHex = systemChannel != null ? systemChannel.colorHex() : "#fbbf24";
    ChatMessagePacket packet = new ChatMessagePacket(
        "SYSTEM",
        "system",
        "System",
        colorHex,
        text,
        false
    );
    gameState.emit(new ChatDeliveredEvent(Set.of(recipient.id), packet));
  }

  public void broadcastSystem(GameState gameState, String message) {
    var packet = new ChatMessagePacket(
        systemChannel.id(),
        "SYSTEM",
        "System",
        systemChannel.colorHex(),
        message,
        false
    );
    Set<String> recipientIds = gameState.actors().stream()
        .map(actor -> actor.id)
        .collect(Collectors.toSet());

    gameState.emit(new ChatDeliveredEvent(recipientIds, packet));
  }

  private List<Actor> resolveListeners(GameState gameState, Actor speaker, ChatChannel channel) {
    return switch (channel.scope()) {
      case GLOBAL -> List.copyOf(gameState.actors());
      case MAP -> gameState.actors().stream()
          .filter(actor -> Objects.equals(actor.mapId, speaker.mapId))
          .toList();
      case NEIGHBORING_MAPS -> {
        Set<String> audibleMaps = new HashSet<>();
        audibleMaps.add(speaker.mapId);
        gameState.getMap(speaker.mapId)
            .map(TileMap::neighbors)
            .ifPresent(neighbors -> audibleMaps.addAll(neighbors.values()));

        yield gameState.actors().stream()
            .filter(actor -> audibleMaps.contains(actor.mapId))
            .toList();
      }
      case PROXIMITY -> gameState.actors().stream()
          .filter(actor -> Objects.equals(actor.mapId, speaker.mapId))
          .filter(actor -> speaker.distance(actor) <= channel.rangePixels())
          .toList();
    };
  }

  private ChatChannel resolveChannel(String input) {
    String lower = input.toLowerCase();
    for (ChatChannel channel : channels) {
      String prefix = channel.commandPrefix();
      if (matchesPrefix(prefix, lower)) {
        return channel;
      }
    }
    return defaultChannel;
  }

  private String stripPrefix(String input, ChatChannel channel) {
    String prefix = channel.commandPrefix();
    if (matchesPrefix(prefix, input.toLowerCase())) {
      return input.substring(prefix.length()).trim();
    }
    return input;
  }

  private ChatChannel findById(String id) {
    return channels.stream()
        .filter(channel -> id.equals(channel.id()))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("Missing required chat channel seed: " + id));
  }

  private static boolean matchesPrefix(String prefix, String input) {
    return prefix != null && !prefix.isEmpty() && input.startsWith(prefix.toLowerCase());
  }

  public boolean isChannelCommand(String rawInput) {
    if (rawInput == null || rawInput.isBlank()) {
      return false;
    }
    String lowerTrimmed = rawInput.trim().toLowerCase();
    for (ChatChannel channel : channels) {
      String prefix = channel.commandPrefix();
      if (prefix == null || prefix.isEmpty()) {
        continue;
      }
      String lowerPrefix = prefix.toLowerCase();
      String trimmedPrefix = lowerPrefix.trim();
      if (lowerTrimmed.startsWith(lowerPrefix) || lowerTrimmed.equals(trimmedPrefix)) {
        return true;
      }
    }
    return false;
  }
}
