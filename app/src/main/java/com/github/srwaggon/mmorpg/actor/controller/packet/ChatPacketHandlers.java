package com.github.srwaggon.mmorpg.actor.controller.packet;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.command.CommandChain;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;

import static com.github.srwaggon.mmorpg.net.Packet.ChatInputPacket;

public final class ChatPacketHandlers {

  private ChatPacketHandlers() {}

  public static void registerAll(
      PacketDispatcher.Builder builder,
      CommandChain commandChain,
      ChatService chatService
  ) {
    builder.register(ChatInputPacket.class, invocation -> {
      GameState gameState = invocation.gameState();
      Actor actor = invocation.actor();
      String rawText = invocation.packet().rawText();
      if (!commandChain.tryDispatch(gameState, actor, rawText)) {
        chatService.speak(gameState, actor, rawText);
      }
    });
  }
}
