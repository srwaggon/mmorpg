package com.github.srwaggon.mmorpg.chat.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record ChatMessagePacket(
    String channelId,
    String senderId,
    String senderName,
    String colorHex,
    String text,
    boolean showSpeechBubble
) implements Packet {}
