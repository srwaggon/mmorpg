const EQUIPMENT_SLOT_DEFS = [
  {slot: "HEAD", label: "Head"},
  {slot: "CHEST", label: "Chest"},
  {slot: "LEGS", label: "Legs"},
  {slot: "HAND_MAIN", label: "Main"},
  {slot: "HAND_OFF", label: "Off"},
  {slot: "FEET", label: "Feet"},
];

function ensureStylesheetLoaded() {
  if (document.getElementById("inventory-drawer-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "inventory-drawer-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("./inventory.css", import.meta.url).href;
  document.head.appendChild(link);
}

export class InventoryDrawer {
  constructor(spriteRegistry, {
    getDraggedContainerSlot = () => null,
    consumeDraggedContainerSlot = () => null,
    isJoined,
    onDropSlot,
    onMoveSlot,
    onReceiveFromContainer = () => {},
    onUnequipSlot,
    onUseOrEquipSlot,
  }) {
    ensureStylesheetLoaded();

    this.getDraggedContainerSlot = getDraggedContainerSlot;
    this.consumeDraggedContainerSlot = consumeDraggedContainerSlot;
    this.sprites = spriteRegistry;
    this.isJoined = isJoined;
    this.onDropSlot = onDropSlot;
    this.onUnequipSlot = onUnequipSlot;
    this.onMoveSlot = onMoveSlot;
    this.onReceiveFromContainer = onReceiveFromContainer;
    this.onUseOrEquipSlot = onUseOrEquipSlot;

    this.enabled = false;
    this.capacity = 20;
    this.slotsByIndex = new Map();
    this.equippedBySlot = new Map();
    this.draggedSlotIndex = null;
    this.animatedThumbs = [];

    this.#buildDom();
    this.#bindHotkey();
    this.render();
  }


  toggle() {
    this.enabled = !this.enabled;
    this.container.classList.toggle("is-open", this.enabled);
    if (this.enabled) {
      this.render();
    } else {
      this.#hideTooltip();
    }
  }

  setState(inventoryPacket) {
    this.capacity = inventoryPacket?.capacity ?? 20;
    this.slotsByIndex.clear();
    for (const slotItem of inventoryPacket?.slots ?? []) {
      this.slotsByIndex.set(slotItem.slotIndex, slotItem);
    }

    this.equippedBySlot.clear();
    const equippedMap = inventoryPacket?.equipped ?? {};
    for (const [slotKey, equippedItem] of Object.entries(equippedMap)) {
      if (equippedItem) {
        this.equippedBySlot.set(slotKey, equippedItem);
      }
    }

    if (this.enabled) {
      this.render();
    }
  }

  renderAnimations(nowMs) {
    if (!this.enabled) {
      return;
    }
    for (const {canvas, spriteId} of this.animatedThumbs) {
      this.sprites.renderThumbnail(canvas, spriteId, {
        nowMs,
        fallbackColor: "#facc15",
      });
    }
  }

  render() {
    this.#hideTooltip();
    this.animatedThumbs = [];
    this.#renderEquipmentSlots();
    this.#renderBagSlots();
  }

  #buildDom() {
    this.container = document.createElement("aside");
    this.container.className = "inventory-drawer";

    const header = document.createElement("div");
    header.className = "inventory-header";

    const title = document.createElement("span");
    title.textContent = "INVENTORY & GEAR [B]";

    const closeButton = document.createElement("button");
    closeButton.type = "button";
    closeButton.className = "inventory-close-btn";
    closeButton.textContent = "×";
    closeButton.addEventListener("click", () => this.toggle());

    header.append(title, closeButton);

    const equipLabel = document.createElement("div");
    equipLabel.className = "inventory-section-label";
    equipLabel.textContent = "Equipped";

    this.equipmentGrid = document.createElement("div");
    this.equipmentGrid.className = "inventory-equipment-grid";

    const bagLabel = document.createElement("div");
    bagLabel.className = "inventory-section-label";
    bagLabel.textContent = "Backpack";

    this.bagGrid = document.createElement("div");
    this.bagGrid.className = "inventory-bag-grid";

    this.floatingTooltip = document.createElement("div");
    this.floatingTooltip.className = "inventory-floating-tooltip";

    const hint = document.createElement("div");
    hint.className = "inventory-hint";
    hint.textContent = "LMB: Equip/Use | Drag: Move or Drop";

    this.container.append(
        header,
        equipLabel,
        this.equipmentGrid,
        bagLabel,
        this.bagGrid,
        hint
    );
    document.body.append(this.floatingTooltip);
    const mountTarget = document.getElementById("rightDock") ?? document.body;
    mountTarget.appendChild(this.container);
  }

  #bindHotkey() {
    window.addEventListener("keydown", (keyboardEvent) => {
      const tagName = keyboardEvent.target?.tagName;
      if (tagName === "INPUT" || tagName === "TEXTAREA" || tagName === "SELECT") {
        return;
      }
      if (!this.isJoined()) {
        return;
      }
      if (keyboardEvent.code === "KeyB") {
        this.toggle();
      }
    });
  }

  #renderEquipmentSlots() {
    this.equipmentGrid.innerHTML = "";
    for (const {slot, label} of EQUIPMENT_SLOT_DEFS) {
      const equippedItem = this.equippedBySlot.get(slot) ?? null;
      const cell = this.#createSlotCell(equippedItem, label, {
        isEquippedSlot: true,
        onLeftClick: null,
        onRightClick: () => {
          if (equippedItem) {
            this.onUnequipSlot(slot);
          }
        },
      });
      this.equipmentGrid.appendChild(cell);
    }
  }

  #renderBagSlots() {
    this.bagGrid.innerHTML = "";
    for (let index = 0; index < this.capacity; index++) {
      const bagItem = this.slotsByIndex.get(index) ?? null;
      const cell = this.#createSlotCell(bagItem, "", {
        isEquippedSlot: false,
        bagSlotIndex: index,
        onLeftClick: () => {
          if (bagItem) {
            this.onUseOrEquipSlot(index, bagItem);
          }
        },
        onRightClick: () => {
          if (bagItem) {
            this.onDropSlot(index, 1);
          }
        },
      });
      this.bagGrid.appendChild(cell);
    }
  }

  #createSlotCell(item, placeholderText, {
    bagSlotIndex,
    isEquippedSlot,
    onLeftClick,
    onRightClick
  }) {
    const cell = document.createElement("div");
    cell.className = "inventory-slot";

    if (bagSlotIndex !== null) {
      cell.addEventListener("dragover", (event) => {
        const draggingWithinBag = this.draggedSlotIndex !== null && this.draggedSlotIndex !== bagSlotIndex;
        const draggingFromContainer = this.getDraggedContainerSlot?.() !== null;
        if (draggingWithinBag || draggingFromContainer) {
          event.preventDefault();
          if (event.dataTransfer) {
            event.dataTransfer.dropEffect = event.shiftKey ? "copy" : "move";
          }
          cell.classList.add("is-drag-over");
        }
      });

      cell.addEventListener("dragleave", () => {
        cell.classList.remove("is-drag-over");
      });

      cell.addEventListener("drop", (event) => {
        event.preventDefault();
        cell.classList.remove("is-drag-over");

        const draggedContainer = this.consumeDraggedContainerSlot?.();
        if (draggedContainer) {
          const splitQuantity = (event.shiftKey && draggedContainer.item.quantity > 1)
              ? Math.floor(draggedContainer.item.quantity / 2)
              : null;
          this.onReceiveFromContainer?.(draggedContainer.slotIndex, bagSlotIndex, splitQuantity);
          return;
        }

        const fromSlotIndex = this.draggedSlotIndex;
        this.draggedSlotIndex = null;
        if (fromSlotIndex === null || fromSlotIndex === bagSlotIndex) {
          return;
        }
        const sourceItem = this.slotsByIndex.get(fromSlotIndex) ?? null;
        const splitQuantity = (event.shiftKey && sourceItem && sourceItem.quantity > 1)
            ? Math.floor(sourceItem.quantity / 2)
            : null;
        this.onMoveSlot?.(fromSlotIndex, bagSlotIndex, splitQuantity);
      });
    }


    if (!item) {
      if (placeholderText) {
        const placeholder = document.createElement("span");
        placeholder.className = "inventory-slot-placeholder";
        placeholder.textContent = placeholderText;
        cell.appendChild(placeholder);
      }
      return cell;
    }

    if (bagSlotIndex !== null) {
      cell.draggable = true;
      cell.addEventListener("dragstart", (event) => {
        this.draggedSlotIndex = bagSlotIndex;
        this.#hideTooltip();
        cell.classList.add("is-dragging");
        if (event.dataTransfer) {
          event.dataTransfer.effectAllowed = "copyMove";
          event.dataTransfer.setData("text/plain", String(bagSlotIndex));
        }
      });

      cell.addEventListener("dragend", () => {
        this.draggedSlotIndex = null;
        cell.classList.remove("is-dragging");
      });
    }

    cell.classList.add("has-item");

    const thumb = document.createElement("canvas");
    thumb.className = "inventory-slot-thumb";
    thumb.width = 24;
    thumb.height = 24;
    this.sprites.renderThumbnail(thumb, item.spriteId, {fallbackColor: "#facc15"});
    this.animatedThumbs.push({canvas: thumb, spriteId: item.spriteId});
    cell.appendChild(thumb);

    if (item.quantity > 1) {
      const qty = document.createElement("span");
      qty.className = "inventory-slot-qty";
      qty.textContent = `${item.quantity}`;
      cell.appendChild(qty);
    }

    if (item.equipped) {
      cell.classList.add("is-equipped");
      const badge = document.createElement("span");
      badge.className = "inventory-slot-equipped-badge";
      badge.textContent = "E";
      cell.appendChild(badge);
    }

    cell.addEventListener("mouseenter", () => {
      this.#showTooltipForSlot(cell, item, isEquippedSlot);
    });

    cell.addEventListener("mouseleave", () => {
      this.#hideTooltip();
    });

    cell.addEventListener("click", () => onLeftClick?.());
    cell.addEventListener("contextmenu", (event) => {
      event.preventDefault();
      onRightClick?.();
    });

    return cell;
  }

  #showTooltipForSlot(cell, item, isEquippedSlot) {
    this.floatingTooltip.innerHTML = "";

    const title = document.createElement("div");
    title.className = "inventory-tooltip-title";
    title.textContent =
        item.quantity > 1 ? `${item.displayName} (x${item.quantity})` : item.displayName;

    const meta = document.createElement("div");
    meta.className = "inventory-tooltip-meta";
    const slotText = item.equipmentSlot ? ` • ${item.equipmentSlot}` : "";
    meta.textContent = `${item.type}${slotText}`;

    this.floatingTooltip.append(title, meta);

    if (item.weaponProfile) {
      const stats = document.createElement("div");
      stats.className = "inventory-tooltip-stats";
      const {baseDamage, damageType, range, cooldownMs, specificSkillId} = item.weaponProfile;
      const cooldownSeconds = (cooldownMs / 1000).toFixed(2);
      stats.textContent = `${baseDamage} ${damageType} • ${cooldownSeconds}s • Range ${range}px`;
      this.floatingTooltip.appendChild(stats);

      if (specificSkillId) {
        const skillLine = document.createElement("div");
        skillLine.className = "inventory-tooltip-meta";
        skillLine.textContent = `Skill: ${specificSkillId}`;
        this.floatingTooltip.appendChild(skillLine);
      }
    }

    const actionHint = document.createElement("div");
    actionHint.className = "inventory-tooltip-action";
    actionHint.textContent = isEquippedSlot
        ? "Right-click to unequip"
        : item.equipped
            ? "Click to unequip • Drag outside or Right-click to drop"
            : item.equipmentSlot
                ? "Click to equip • Drag outside or Right-click to drop"
                : item.type === "CONSUMABLE"
                    ? "Click to use • Drag outside or Right-click to drop"
                    : "Drag outside or Right-click to drop";

    this.floatingTooltip.appendChild(actionHint);

    this.floatingTooltip.classList.add("is-visible");
    this.#positionTooltipNearCell(cell);
  }

  #positionTooltipNearCell(cell) {
    const slotRect = cell.getBoundingClientRect();
    const tooltipRect = this.floatingTooltip.getBoundingClientRect();
    const margin = 8;

    let left = slotRect.left - tooltipRect.width - margin;
    if (left < margin) {
      left = Math.min(window.innerWidth - tooltipRect.width - margin, slotRect.right + margin);
    }

    const top = Math.max(
        margin,
        Math.min(slotRect.top, window.innerHeight - tooltipRect.height - margin)
    );

    this.floatingTooltip.style.left = `${Math.round(left)}px`;
    this.floatingTooltip.style.top = `${Math.round(top)}px`;
  }

  #hideTooltip() {
    this.floatingTooltip.classList.remove("is-visible");
  }

  isDraggingItem() {
    return this.draggedSlotIndex !== null;
  }

  getDraggedSlot() {
    if (this.draggedSlotIndex === null) {
      return null;
    }
    const item = this.slotsByIndex.get(this.draggedSlotIndex) ?? null;
    return item ? {slotIndex: this.draggedSlotIndex, item} : null;
  }

  consumeDraggedSlot() {
    const slotIndex = this.draggedSlotIndex;
    this.draggedSlotIndex = null;
    if (slotIndex === null) {
      return null;
    }
    const item = this.slotsByIndex.get(slotIndex) ?? null;
    return item ? {slotIndex, item} : null;
  }
}
