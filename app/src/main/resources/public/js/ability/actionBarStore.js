const STORAGE_KEY = "mini_mmorpg_action_bar_v1";
const SLOT_COUNT = 10;

export class ActionBarStore {
  constructor() {
    this.slotCount = SLOT_COUNT;
    this.slots = this.#loadSlots();
    this.abilitiesById = new Map();
    this.cooldownUntilMsByAbilityId = new Map();
    this.pendingTargetedSlotIndex = null;
    this.listeners = new Set();
  }

  setAbilities(abilities = []) {
    this.abilitiesById.clear();
    for (const ability of abilities) {
      this.abilitiesById.set(ability.id, ability);
    }
    // Auto-populate empty bar on first visit so abilities are immediately usable
    if (this.slots.every((slot) => slot === null) && abilities.length > 0) {
      abilities
          .filter((ability) => !ability.passive)
          .slice(0, this.slotCount)
          .forEach((ability, index) => {
            this.slots[index] = {kind: "ability", id: ability.id};
          });
      this.#saveSlots();
    }
    this.#notify();
  }

  getAllAbilities() {
    return Array.from(this.abilitiesById.values());
  }

  getAbility(abilityId) {
    return this.abilitiesById.get(abilityId) ?? null;
  }

  getSlot(index) {
    return this.slots[index] ?? null;
  }

  assignSlot(index, entry) {
    if (index < 0 || index >= this.slotCount) return;
    this.slots[index] = entry ? {...entry} : null;
    this.#saveSlots();
    this.#notify();
  }

  swapSlots(fromIndex, toIndex) {
    if (fromIndex < 0 || fromIndex >= this.slotCount || toIndex < 0 || toIndex >= this.slotCount) {
      return;
    }
    const temp = this.slots[fromIndex];
    this.slots[fromIndex] = this.slots[toIndex];
    this.slots[toIndex] = temp;
    this.#saveSlots();
    this.#notify();
  }

  clearSlot(index) {
    this.assignSlot(index, null);
  }

  startAbilityCooldown(abilityId, cooldownMs, nowMs = performance.now()) {
    if (cooldownMs > 0) {
      this.cooldownUntilMsByAbilityId.set(abilityId, nowMs + cooldownMs);
    }
  }

  getCooldownProgress(abilityId, nowMs = performance.now()) {
    const ability = this.getAbility(abilityId);
    const readyAt = this.cooldownUntilMsByAbilityId.get(abilityId) ?? 0;
    const remainingMs = Math.max(0, readyAt - nowMs);
    const totalMs = ability?.cooldownMs ?? 0;
    const ratio = totalMs > 0 ? Math.min(1, remainingMs / totalMs) : 0;
    return {remainingMs, totalMs, ratio, isReady: remainingMs === 0};
  }

  setPendingTargetedSlot(slotIndex) {
    this.pendingTargetedSlotIndex = slotIndex;
    this.#notify();
  }

  clearPendingTargetedSlot() {
    if (this.pendingTargetedSlotIndex !== null) {
      this.pendingTargetedSlotIndex = null;
      this.#notify();
    }
  }

  subscribe(listener) {
    this.listeners.add(listener);
    return () => this.listeners.delete(listener);
  }

  #notify() {
    for (const listener of this.listeners) {
      listener();
    }
  }

  #loadSlots() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      const parsed = raw ? JSON.parse(raw) : null;
      if (Array.isArray(parsed) && parsed.length === SLOT_COUNT) {
        return parsed;
      }
    } catch {
      // Ignore corrupt storage
    }
    return Array.from({length: SLOT_COUNT}, () => null);
  }

  #saveSlots() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.slots));
    } catch {
      // Ignore storage errors
    }
  }
}
