package com.github.srwaggon.mmorpg.social;

public record ChatChannel(
    String id,
    String commandPrefix,
    String colorHex,
    ChatScope scope,
    float rangePixels,
    boolean showSpeechBubble
) {}
