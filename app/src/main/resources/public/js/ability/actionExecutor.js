export class ActionExecutor {
  constructor({
    actionBarStore,
    worldState,
    getInventorySlots,
    getFacingDirection,
    onCastAbility,
    onUseItem,
    onEquipItem,
  }) {
    this.actionBarStore = actionBarStore;
    this.worldState = worldState;
    this.getInventorySlots = getInventorySlots;
    this.getFacingDirection = getFacingDirection;
    this.onCastAbility = onCastAbility;
    this.onUseItem = onUseItem;
    this.onEquipItem = onEquipItem;
  }

  activateSlot(slotIndex, nowMs = performance.now()) {
    const entry = this.actionBarStore.getSlot(slotIndex);
    if (!entry) return false;

    if (entry.kind === "ability") {
      return this.#activateAbility(slotIndex, entry.id, nowMs);
    }
    if (entry.kind === "item") {
      return this.#activateItem(entry.id);
    }
    return false;
  }

  confirmTargetedCast(worldX, worldY, nowMs = performance.now()) {
    const slotIndex = this.actionBarStore.pendingTargetedSlotIndex;
    if (slotIndex === null) return false;

    const entry = this.actionBarStore.getSlot(slotIndex);
    this.actionBarStore.clearPendingTargetedSlot();

    if (!entry || entry.kind !== "ability") return false;
    const ability = this.actionBarStore.getAbility(entry.id);
    if (!ability) return false;

    const playerActor = this.worldState.getPlayerActor();
    const direction = playerActor?.facing ?? this.getFacingDirection();

    this.actionBarStore.startAbilityCooldown(ability.id, ability.cooldownMs, nowMs);
    this.onCastAbility(ability.id, direction, worldX, worldY);
    return true;
  }

  #activateAbility(slotIndex, abilityId, nowMs) {
    const ability = this.actionBarStore.getAbility(abilityId);
    if (!ability || ability.passive) return false;

    const {isReady} = this.actionBarStore.getCooldownProgress(ability.id, nowMs);
    if (!isReady) return false;

    const playerActor = this.worldState.getPlayerActor();
    const direction = playerActor?.facing ?? this.getFacingDirection();

    // If TargetedPoint and player has a selected target, cast directly on target; otherwise arm ground reticle
    if (ability.deliveryType === "TargetedPoint") {
      const targetId = playerActor?.targetActorId;
      const targetActor = targetId
          ? this.worldState.getSampledActors().find((actor) => actor.id === targetId)
          : null;
      if (targetActor) {
        const targetX = targetActor.x + (targetActor.width ?? 0) / 2;
        const targetY = targetActor.y + (targetActor.height ?? 0) / 2;
        this.actionBarStore.startAbilityCooldown(ability.id, ability.cooldownMs, nowMs);
        this.onCastAbility(ability.id, direction, targetX, targetY);
        return true;
      }

      if (this.actionBarStore.pendingTargetedSlotIndex === slotIndex) {
        this.actionBarStore.clearPendingTargetedSlot();
      } else {
        this.actionBarStore.setPendingTargetedSlot(slotIndex);
      }
      return true;
    }

    this.actionBarStore.startAbilityCooldown(ability.id, ability.cooldownMs, nowMs);
    this.onCastAbility(ability.id, direction, null, null);
    return true;
  }

  #activateItem(itemId) {
    const slots = this.getInventorySlots() ?? [];
    const matchIndex = slots.findIndex((slot) => slot && (slot.itemId ?? slot.id) === itemId && slot.quantity > 0);
    if (matchIndex === -1) return false;

    const slotItem = slots[matchIndex];
    if (slotItem.equipmentSlot) {
      this.onEquipItem(matchIndex);
    } else {
      this.onUseItem(matchIndex);
    }
    return true;
  }
}
