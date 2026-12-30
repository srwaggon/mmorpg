package com.github.srwaggon.mmorpg.chat;

import java.util.Set;

import com.github.srwaggon.mmorpg.chat.net.ChatMessagePacket;

public record ChatDeliveredEvent(
    Set<String> recipientActorIds,
    ChatMessagePacket message
) {}
