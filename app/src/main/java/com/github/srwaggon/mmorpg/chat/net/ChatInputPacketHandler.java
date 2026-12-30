package com.github.srwaggon.mmorpg.chat.net;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.command.CommandChain;
import com.github.srwaggon.mmorpg.net.packet.PacketHandler;
import com.github.srwaggon.mmorpg.net.packet.PacketInvocation;
import com.github.srwaggon.mmorpg.world.GameState;

public class ChatInputPacketHandler implements PacketHandler<ChatInputPacket> {
  private final CommandChain commandChain;
  private final ChatService chatService;

  public ChatInputPacketHandler(CommandChain commandChain, ChatService chatService) {
    this.commandChain = commandChain;
    this.chatService = chatService;
  }

  @Override
  public void handle(PacketInvocation<ChatInputPacket> invocation) {
    GameState gameState = invocation.gameState();
    Actor actor = invocation.actor();
    String rawText = invocation.packet().rawText();
    if (!commandChain.tryDispatch(gameState, actor, rawText)) {
      chatService.speak(gameState, actor, rawText);
    }
  }
}
