package com.github.srwaggon.mmorpg.chat;

import java.util.Set;

import static com.github.srwaggon.mmorpg.net.Packet.ChatMessagePacket;

public record ChatDeliveredEvent(
    Set<String> recipientActorIds,
    ChatMessagePacket message
) {}
