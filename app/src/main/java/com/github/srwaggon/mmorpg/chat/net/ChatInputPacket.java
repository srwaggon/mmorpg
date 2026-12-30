package com.github.srwaggon.mmorpg.chat.net;

import com.github.srwaggon.mmorpg.net.packet.Packet;

public record ChatInputPacket(String rawText) implements Packet {}
