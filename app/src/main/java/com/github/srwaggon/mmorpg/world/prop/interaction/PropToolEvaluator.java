package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.profile.ToolInfluenceMode;
import com.github.srwaggon.mmorpg.world.prop.profile.ToolLocation;
import com.github.srwaggon.mmorpg.world.prop.profile.ToolRequirement;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class PropToolEvaluator {

  public record ToolEvaluation(boolean allowed, boolean bonusApplied, @Nullable ItemStack matchedTool) {}

  private final ChatService chatService;

  public PropToolEvaluator(ChatService chatService) {
    this.chatService = Objects.requireNonNull(chatService);
  }

  public ToolEvaluation evaluate(GameState gameState, Actor actor, ToolRequirement requirement) {
    if (requirement == null || requirement.mode() == ToolInfluenceMode.NONE) {
      return new ToolEvaluation(true, false, null);
    }

    Optional<ItemStack> matchingTool = findMatchingTool(actor, requirement);
    if (matchingTool.isPresent()) {
      boolean isEnhanced = requirement.mode() == ToolInfluenceMode.ENHANCEMENT;
      return new ToolEvaluation(true, isEnhanced, matchingTool.get());
    }

    if (requirement.mode() == ToolInfluenceMode.REQUIRED) {
      String label = requirement.requiredTag() != null
          ? requirement.requiredTag()
          : (requirement.requiredItemId() != null ? requirement.requiredItemId() : "appropriate tool");
      chatService.sendSystemToActor(gameState, actor, "Requires a " + label + ".");
      return new ToolEvaluation(false, false, null);
    }

    return new ToolEvaluation(true, false, null);
  }

  private Optional<ItemStack> findMatchingTool(Actor actor, ToolRequirement requirement) {
    Stream<ItemStack> candidates = requirement.location() == ToolLocation.INVENTORY
        ? actor.getInventory().slotsSnapshot().stream().filter(Objects::nonNull)
        : Stream.of(EquipmentSlot.HAND_MAIN, EquipmentSlot.HAND_OFF)
            .map(slot -> actor.getEquipment().itemInSlot(slot))
            .flatMap(Optional::stream);

    return candidates
        .filter(stack -> requirement.matches(stack.item()))
        .findFirst();
  }
}
