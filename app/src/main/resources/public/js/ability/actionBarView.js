function ensureStylesheetLoaded() {
  if (document.getElementById("action-bar-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "action-bar-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("./actionBar.css", import.meta.url).href;
  document.head.appendChild(link);
}

export class ActionBarView {
  constructor(spriteRegistry, {
    actionBarStore,
    keybindStore,
    getDraggedAbility = () => null,
    getDraggedInventorySlot = () => null,
    getItemCatalogEntry = () => null,
    getInventoryItemCount = () => 0,
    onActivateSlot,
    onToggleAbilities,
    onOpenKeybinds,
    tooltip = null,
  }) {
    ensureStylesheetLoaded();

    this.sprites = spriteRegistry;
    this.actionBarStore = actionBarStore;
    this.keybindStore = keybindStore;
    this.getDraggedAbility = getDraggedAbility;
    this.getDraggedInventorySlot = getDraggedInventorySlot;
    this.getItemCatalogEntry = getItemCatalogEntry;
    this.getInventoryItemCount = getInventoryItemCount;
    this.onActivateSlot = onActivateSlot;
    this.onToggleAbilities = onToggleAbilities;
    this.onOpenKeybinds = onOpenKeybinds;
    this.tooltip = tooltip;

    this.draggedBarSlotIndex = null;
    this.slotViews = [];

    this.#buildDom();
    this.actionBarStore.subscribe(() => this.render());
    this.keybindStore.subscribe(() => this.render());
    this.render();
  }

  show() {
    this.container.classList.add("is-visible");
    this.render();
  }

  renderAnimations(nowMs) {
    if (!this.container.classList.contains("is-visible")) {
      return;
    }
    for (let index = 0; index < this.slotViews.length; index += 1) {
      const view = this.slotViews[index];
      const entry = this.actionBarStore.getSlot(index);
      if (!entry) continue;

      if (view.spriteId) {
        this.sprites.renderThumbnail(view.thumb, view.spriteId, {
          nowMs,
          fallbackColor: "#38bdf8",
        });
      }

      if (entry.kind === "ability") {
        const {remainingMs, isReady} = this.actionBarStore.getCooldownProgress(entry.id, nowMs);
        view.cooldownOverlay.classList.toggle("is-active", !isReady);
        if (!isReady) {
          view.cooldownOverlay.textContent = `${(remainingMs / 1000).toFixed(1)}s`;
        }
      } else {
        view.cooldownOverlay.classList.remove("is-active");
      }
    }
  }

  render() {
    for (let index = 0; index < this.slotViews.length; index += 1) {
      const view = this.slotViews[index];
      const entry = this.actionBarStore.getSlot(index);
      const isArmed = this.actionBarStore.pendingTargetedSlotIndex === index;

      view.cell.classList.toggle("is-armed", isArmed);
      view.keyLabel.textContent = this.keybindStore.getPrimaryLabel(`hotbar_${index}`);
      view.qtyLabel.textContent = "";
      view.cooldownOverlay.classList.remove("is-active");
      view.spriteId = null;

      if (!entry) {
        view.cell.draggable = false;
        view.thumb.hidden = true;
        continue;
      }

      view.cell.draggable = true;
      view.thumb.hidden = false;

      if (entry.kind === "ability") {
        const ability = this.actionBarStore.getAbility(entry.id);
        view.spriteId = ability?.iconSpriteId ?? "icon_ability_default";
        this.sprites.renderThumbnail(view.thumb, view.spriteId, {fallbackColor: "#38bdf8"});
      } else if (entry.kind === "item") {
        const itemDef = this.getItemCatalogEntry(entry.id);
        const count = this.getInventoryItemCount(entry.id);
        view.spriteId = itemDef?.spriteId ?? null;
        this.sprites.renderThumbnail(view.thumb, view.spriteId, {fallbackColor: "#facc15"});
        view.qtyLabel.textContent = String(count);
      }
    }
  }

  #buildDom() {
    this.container = document.createElement("div");
    this.container.className = "action-bar";

    for (let index = 0; index < this.actionBarStore.slotCount; index += 1) {
      const view = this.#createSlotElement(index);
      this.slotViews.push(view);
      this.container.appendChild(view.cell);
    }

    const controls = document.createElement("div");
    controls.className = "action-bar-controls";

    const abilitiesBtn = document.createElement("button");
    abilitiesBtn.type = "button";
    abilitiesBtn.className = "action-bar-btn";
    abilitiesBtn.textContent = "Skills";
    abilitiesBtn.addEventListener("click", () => this.onToggleAbilities?.());

    const keysBtn = document.createElement("button");
    keysBtn.type = "button";
    keysBtn.className = "action-bar-btn";
    keysBtn.textContent = "Keys";
    keysBtn.addEventListener("click", () => this.onOpenKeybinds?.());

    controls.append(abilitiesBtn, keysBtn);
    this.container.appendChild(controls);

    const gameColumn = document.querySelector(".game-column") ?? document.body;
    const chatPanel = gameColumn.querySelector(".chat-panel")
    if (chatPanel && chatPanel.parentElement === gameColumn) {
      gameColumn.insertBefore(this.container, chatPanel);
    } else {
      gameColumn.appendChild(this.container);
    }
  }

  #createSlotElement(slotIndex) {
    const cell = document.createElement("div");
    cell.className = "action-slot";

    const keyLabel = document.createElement("span");
    keyLabel.className = "action-slot-key";

    const thumb = document.createElement("canvas");
    thumb.className = "action-slot-thumb";
    thumb.width = 28;
    thumb.height = 28;
    thumb.hidden = true;

    const qtyLabel = document.createElement("span");
    qtyLabel.className = "action-slot-qty";

    const cooldownOverlay = document.createElement("div");
    cooldownOverlay.className = "action-slot-cooldown";

    cell.append(keyLabel, thumb, qtyLabel, cooldownOverlay);

    cell.addEventListener("click", () => this.onActivateSlot?.(slotIndex));
    cell.addEventListener("contextmenu", (event) => {
      event.preventDefault();
      this.actionBarStore.clearSlot(slotIndex);
      this.tooltip?.hide();
    });

    cell.addEventListener("mouseenter", () => this.#showSlotTooltip(cell, slotIndex));
    cell.addEventListener("mouseleave", () => this.tooltip?.hide());

    cell.addEventListener("dragstart", (event) => {
      this.draggedBarSlotIndex = slotIndex;
      if (event.dataTransfer) {
        event.dataTransfer.effectAllowed = "copyMove";
        event.dataTransfer.setData("text/plain", `actionbar:${slotIndex}`);
      }
      this.tooltip?.hide();
    });

    cell.addEventListener("dragend", () => {
      this.draggedBarSlotIndex = null;
    });

    cell.addEventListener("dragover", (event) => {
      const canDrop = this.draggedBarSlotIndex !== null
          || this.getDraggedAbility?.() !== null
          || this.getDraggedInventorySlot?.() !== null;
      if (canDrop) {
        event.preventDefault();
        cell.classList.add("is-drag-over");
      }
    });

    cell.addEventListener("dragleave", () => cell.classList.remove("is-drag-over"));

    cell.addEventListener("drop", (event) => {
      event.preventDefault();
      cell.classList.remove("is-drag-over");

      if (this.draggedBarSlotIndex !== null) {
        const fromIndex = this.draggedBarSlotIndex;
        this.draggedBarSlotIndex = null;
        if (fromIndex !== slotIndex) {
          this.actionBarStore.swapSlots(fromIndex, slotIndex);
        }
        return;
      }

      const draggedAbility = this.getDraggedAbility?.();
      if (draggedAbility) {
        this.actionBarStore.assignSlot(slotIndex, {kind: "ability", id: draggedAbility.id});
        return;
      }

      const draggedBagSlot = this.getDraggedInventorySlot?.();
      if (draggedBagSlot?.item) {
        const itemId = draggedBagSlot.item.itemId ?? draggedBagSlot.item.id
        this.actionBarStore.assignSlot(slotIndex, {kind: "item", id: itemId});
      }
    });

    return {cell, keyLabel, thumb, qtyLabel, cooldownOverlay, spriteId: null};
  }

  #showSlotTooltip(cell, slotIndex) {
    if (!this.tooltip) return;
    const entry = this.actionBarStore.getSlot(slotIndex);
    if (!entry) return;

    if (entry.kind === "ability") {
      const ability = this.actionBarStore.getAbility(entry.id);
      if (!ability) return;
      this.tooltip.show(cell, {
        displayName: ability.displayName,
        type: `${ability.deliveryType} • ${(ability.cooldownMs / 1000).toFixed(1)}s CD`,
        quantity: 1,
      }, {actionHint: "Click or press hotkey • Right-click to clear"});
    } else if (entry.kind === "item") {
      const itemDef = this.getItemCatalogEntry(entry.id);
      if (!itemDef) return;
      this.tooltip.show(cell, {
        ...itemDef,
        quantity: this.getInventoryItemCount(entry.id),
      }, {actionHint: "Click or press hotkey to use/equip • Right-click to clear"});
    }
  }
}
