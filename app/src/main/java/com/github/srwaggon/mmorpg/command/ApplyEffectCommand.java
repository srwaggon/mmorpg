package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.effect.Effect;
import com.github.srwaggon.mmorpg.effect.EffectApplier;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;
import com.github.srwaggon.mmorpg.world.GameState;

import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ApplyEffectCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "effect",
      "Usage: /effect <damage|heal|knockback> <amount> [damageType] [target]",
      "Apply an instant effect to yourself or your selected target ('target')."
  );

  private final EffectApplier effectApplier;
  private final ChatService chatService;
  private final Clock clock;

  public ApplyEffectCommand(EffectApplier effectApplier, ChatService chatService, Clock clock) {
    this.effectApplier = effectApplier;
    this.chatService = chatService;
    this.clock = clock;
  }

  @Override
  public CommandMetadata metadata() {
    return METADATA;
  }

  @Override
  public boolean tryExecute(CommandInvocation invocation) {
    if (!METADATA.matches(invocation.commandName())) {
      return false;
    }

    GameState gameState = invocation.gameState();
    Actor sender = invocation.sender();
    List<String> args = invocation.arguments();

    if (args.size() < 2 || args.size() > 4) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    String kind = args.get(0).toLowerCase(Locale.ROOT);
    float amount;
    try {
      amount = Float.parseFloat(args.get(1));
    } catch (NumberFormatException exception) {
      chatService.sendSystemToActor(gameState, sender, "Amount must be numeric.");
      return true;
    }

    boolean targetSelected = args.stream().skip(2).anyMatch(arg -> "target".equalsIgnoreCase(arg));
    Actor target = sender;
    if (targetSelected) {
      if (sender.targetActorId == null) {
        chatService.sendSystemToActor(gameState, sender, "No target selected.");
        return true;
      }
      Optional<Actor> targetOpt = gameState.findActor(sender.targetActorId);
      if (targetOpt.isEmpty()) {
        chatService.sendSystemToActor(gameState, sender, "Selected target no longer exists.");
        return true;
      }
      target = targetOpt.get();
    }

    Effect effect = switch (kind) {
      case "damage" -> {
        DamageType damageType = resolveDamageType(args);
        yield new Effect.InstantDamage(Math.round(amount), damageType, false);
      }
      case "heal" -> new Effect.InstantHeal(Math.round(amount));
      case "knockback" -> new Effect.KnockbackImpulse(amount);
      default -> null;
    };

    if (effect == null) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    effectApplier.apply(gameState, sender, sender, sender.facing, target, effect, clock.millis());
    chatService.sendSystemToActor(gameState, sender, "Applied " + kind + " (" + amount + ") to " + target.name + ".");
    return true;
  }

  private DamageType resolveDamageType(List<String> args) {
    for (int i = 2; i < args.size(); i++) {
      String candidate = args.get(i).toUpperCase(Locale.ROOT);
      if ("TARGET".equals(candidate)) {
        continue;
      }
      try {
        return DamageType.valueOf(candidate);
      } catch (IllegalArgumentException ignored) {
      }
    }
    return DamageType.PHYSICAL;
  }
}
