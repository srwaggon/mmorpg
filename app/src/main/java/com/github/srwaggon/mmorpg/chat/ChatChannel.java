package com.github.srwaggon.mmorpg.chat;

public record ChatChannel(
    String id,
    String commandPrefix,
    String colorHex,
    ChatScope scope,
    float rangePixels,
    boolean showSpeechBubble
) {}
