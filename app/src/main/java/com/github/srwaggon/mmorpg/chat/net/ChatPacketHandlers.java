package com.github.srwaggon.mmorpg.chat.net;

import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.command.CommandChain;
import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;

public final class ChatPacketHandlers {

  private ChatPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      CommandChain commandChain,
      ChatService chatService
  ) {
    builder.register(ChatInputPacket.class, new ChatInputPacketHandler(commandChain, chatService));
  }
}
