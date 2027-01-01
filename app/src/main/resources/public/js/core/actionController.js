import {AbilityDrawer} from "../ability/abilityDrawer.js";
import {ActionBarStore} from "../ability/actionBarStore.js";
import {ActionBarView} from "../ability/actionBarView.js";
import {ActionExecutor} from "../ability/actionExecutor.js";
import {KeybindModal} from "./keybindModal.js";

export class ActionController {
  constructor(sprites, {
    worldState,
    network,
    getFacingDirection,
    getDraggedInventorySlot,
    keybindStore,
    onToggleEditor,
    onToggleInventory,
    tooltip,
  }) {
    this.keybindStore = keybindStore;
    this.actionBarStore = new ActionBarStore();
    this.itemCatalogById = new Map();
    this.latestInventorySlots = [];

    this.keybindModal = new KeybindModal(this.keybindStore);

    this.executor = new ActionExecutor({
      actionBarStore: this.actionBarStore,
      worldState,
      getInventorySlots: () => this.latestInventorySlots,
      getFacingDirection,
      onCastAbility: (abilityId, direction, targetX, targetY) => {
        network.sendCastAbility(abilityId, direction, targetX, targetY);
      },
      onUseItem: (slotIndex) => network.sendUseItem(slotIndex),
      onEquipItem: (slotIndex) => network.sendEquipItem(slotIndex),
    });

    this.abilityDrawer = new AbilityDrawer(sprites, {
      actionBarStore: this.actionBarStore,
      keybindStore: this.keybindStore,
      onOpenKeybinds: () => this.keybindModal.open(),
    });

    this.actionBarView = new ActionBarView(sprites, {
      actionBarStore: this.actionBarStore,
      keybindStore: this.keybindStore,
      getDraggedAbility: () => this.abilityDrawer.getDraggedAbility(),
      getDraggedInventorySlot,
      getItemCatalogEntry: (itemId) => this.itemCatalogById.get(itemId) ?? null,
      getInventoryItemCount: (itemId) => this.#countInventoryItem(itemId),
      onActivateSlot: (slotIndex) => this.executor.activateSlot(slotIndex, performance.now()),
      onToggleAbilities: () => this.abilityDrawer.toggle(),
      onOpenKeybinds: () => this.keybindModal.open(),
      tooltip,
    });

    this.onToggleEditor = onToggleEditor;
    this.onToggleInventory = onToggleInventory;
  }

  onWelcome(welcomeMessage) {
    this.itemCatalogById.clear();
    for (const item of welcomeMessage.itemCatalog ?? []) {
      this.itemCatalogById.set(item.id, item);
    }
    this.actionBarStore.setAbilities(welcomeMessage.abilities ?? []);
    this.actionBarView.show();
  }

  syncInventory(inventoryPacket) {
    this.latestInventorySlots = inventoryPacket?.slots ?? [];
    this.actionBarView.render();
  }

  hasPendingTargetedCast() {
    return this.actionBarStore.pendingTargetedSlotIndex !== null;
  }

  confirmTargetedCast(worldX, worldY) {
    return this.executor.confirmTargetedCast(worldX, worldY, performance.now());
  }

  cancelTargetedCast() {
    this.actionBarStore.clearPendingTargetedSlot();
  }

  handleActionTriggered(actionId) {
    if (actionId === "toggle_abilities") {
      this.abilityDrawer.toggle();
      return;
    }
    if (actionId === "toggle_editor") {
      this.onToggleEditor?.();
      return;
    }
    if (actionId === "toggle_inventory") {
      this.onToggleInventory?.();
      return;
    }
    if (actionId.startsWith("hotbar_")) {
      const slotIndex = Number.parseInt(actionId.slice("hotbar_".length), 10);
      if (!Number.isNaN(slotIndex)) {
        this.executor.activateSlot(slotIndex, performance.now());
      }
    }
  }

  renderAnimations(nowMs) {
    this.actionBarView.renderAnimations(nowMs);
    this.abilityDrawer.renderAnimations(nowMs);
  }

  #countInventoryItem(itemId) {
    let total = 0;
    for (const slot of this.latestInventorySlots) {
      if (slot && (slot.itemId ?? slot.id) === itemId) {
        total += slot.quantity ?? 0;
      }
    }
    return total;
  }
}
