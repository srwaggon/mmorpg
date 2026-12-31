package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.profile.LockProfile;

import java.util.Objects;
import java.util.Optional;

public class PropLockResolver {

  private final ChatService chatService;

  public PropLockResolver(ChatService chatService) {
    this.chatService = Objects.requireNonNull(chatService);
  }

  /**
   * Ensures the prop is unlocked before interaction proceeds.
   * Returns true if the prop is unlocked (or was just unlocked with a key),
   * or false if the prop remains locked.
   */
  public boolean ensureUnlocked(GameState gameState, Actor actor, Prop prop) {
    if (!prop.isLocked()) {
      return true;
    }
    LockProfile lock = prop.definition().lockProfile();
    if (lock == null) {
      return true;
    }
    if (lock.ownerBypassesLock() && prop.ownerActorId().map(actor.id::equals).orElse(false)) {
      return true;
    }

    int matchingSlot = findMatchingKeySlot(actor, lock);
    if (matchingSlot < 0) {
      String message = (lock.lockedMessage() != null && !lock.lockedMessage().isBlank())
          ? lock.lockedMessage()
          : "It's locked.";
      chatService.sendSystemToActor(
          gameState,
          actor,
          "[" + prop.definition().displayName() + "] " + message
      );
      return false;
    }

    ItemStack keyStack = actor.inventory.itemAt(matchingSlot).orElseThrow();
    unlock(actor, prop, lock, matchingSlot, keyStack);
    String suffix = lock.consumeKey()
        ? "Unlocked using " + keyStack.item().displayName() + " (consumed)."
        : "Unlocked using " + keyStack.item().displayName() + ".";
    chatService.sendSystemToActor(
        gameState,
        actor,
        "[" + prop.definition().displayName() + "] " + suffix
    );
    return true;
  }

  private int findMatchingKeySlot(Actor actor, LockProfile lock) {
    for (int slot = 0; slot < actor.inventory.capacity(); slot++) {
      Optional<ItemStack> stackOpt = actor.inventory.itemAt(slot);
      if (stackOpt.isEmpty()) {
        continue;
      }
      ItemDefinition item = stackOpt.get().item();
      boolean matchesId = lock.requiredItemId() != null && lock.requiredItemId().equals(item.id());
      boolean matchesTag = lock.requiredTag() != null && item.hasTag(lock.requiredTag());
      if (matchesId || matchesTag) {
        return slot;
      }
    }
    return -1;
  }

  public boolean keyMatchesLock(ItemDefinition keyItem, LockProfile lock) {
    boolean matchesId = lock.requiredItemId() != null && lock.requiredItemId().equals(keyItem.id());
    boolean matchesTag = lock.requiredTag() != null && keyItem.hasTag(lock.requiredTag());
    return matchesId || matchesTag;
  }

  /**
   * Attempts to lock or unlock the prop directly using a specific key item stack.
   * Returns true if the key matched this prop (whether toggled or rejected with a message).
   */
  public boolean tryUseKeyOnProp(
      GameState gameState,
      Actor actor,
      Prop prop,
      int keySlotIndex,
      ItemStack keyStack
  ) {
    LockProfile lock = prop.definition().lockProfile();
    if (lock == null || !keyMatchesLock(keyStack.item(), lock)) {
      return false;
    }

    if (prop.isLocked()) {
      unlock(actor, prop, lock, keySlotIndex, keyStack);
      chatService.sendSystemToActor(gameState, actor, "[" + prop.definition().displayName() + "] Unlocked.");
      return true;
    }

    if (!lock.allowPlayerRelock()) {
      chatService.sendSystemToActor(gameState, actor, "[" + prop.definition().displayName() + "] This cannot be re-locked.");
      return true;
    }
    if (prop.isOpen()) {
      chatService.sendSystemToActor(gameState, actor, "[" + prop.definition().displayName() + "] Close it before locking.");
      return true;
    }

    prop.lock();
    chatService.sendSystemToActor(gameState, actor, "[" + prop.definition().displayName() + "] Locked.");
    return true;
  }

  private void unlock(Actor actor, Prop prop, LockProfile lock, int matchingSlot, ItemStack keyStack) {
    if (lock.consumeKey()) {
      consumeOneFromSlot(actor, matchingSlot, keyStack);
    }
    prop.unlock();
  }

  private void consumeOneFromSlot(Actor actor, int slotIndex, ItemStack stack) {
    if (stack.quantity() <= 1) {
      actor.inventory.removeSlot(slotIndex);
      actor.equipment.onInventorySlotCleared(slotIndex);
    } else {
      actor.inventory.setSlot(slotIndex, stack.withQuantity(stack.quantity() - 1));
    }
    actor.inventoryDirty = true;
  }

}
