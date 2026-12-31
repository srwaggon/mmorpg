package com.github.srwaggon.mmorpg.world.prop.sign;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionBehavior;

import java.util.List;

public class SignInteractionBehavior implements PropInteractionBehavior {

  private final ChatService chatService;

  public SignInteractionBehavior(
      ChatService chatService
  ) {
    this.chatService = chatService;
  }

  @Override
  public boolean supports(Prop prop) {
    return prop.definition().signProfile() != null || prop.customText().isPresent();
  }

  @Override
  public boolean interact(GameState gameState, Actor actor, Prop prop, long nowMs) {
    SignProfile signProfile = prop.definition().signProfile();
    List<String> lines = prop.customText()
        .map(List::of)
        .orElseGet(() -> signProfile != null ? signProfile.lines() : List.of());

    for (String line : lines) {
      chatService.sendSystemToActor(gameState, actor, "[" + prop.definition().displayName() + "] " + line);
    }
    return !lines.isEmpty();
  }

}
