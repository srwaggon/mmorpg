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
    keybindStore = null,
    onDropSlot,
    onMoveSlot,
    onReceiveFromContainer = () => {
    },
    onUnequipSlot,
    onUseOrEquipSlot,
    tooltip,
  }) {
    ensureStylesheetLoaded();

    this.getDraggedContainerSlot = getDraggedContainerSlot;
    this.consumeDraggedContainerSlot = consumeDraggedContainerSlot;
    this.sprites = spriteRegistry;
    this.keybindStore = keybindStore;
    this.onDropSlot = onDropSlot;
    this.onUnequipSlot = onUnequipSlot;
    this.onMoveSlot = onMoveSlot;
    this.onReceiveFromContainer = onReceiveFromContainer;
    this.onUseOrEquipSlot = onUseOrEquipSlot;
    this.tooltip = tooltip;

    this.enabled = false;
    this.capacity = 20;
    this.slotsByIndex = new Map();
    this.equippedBySlot = new Map();
    this.draggedSlotIndex = null;
    this.animatedThumbs = [];

    this.#buildDom();
    this.keybindStore?.subscribe(() => this.render())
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
    const keyLabel = this.keybindStore?.getPrimaryLabel("toggle_inventory");
    this.titleLabel.textContent = keyLabel ? `INVENTORY & GEAR [${keyLabel}]` : "INVENTORY & GEAR";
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
    this.titleLabel = title;
    const keyLabel = this.keybindStore?.getPrimaryLabel("toggle_inventory");
    this.titleLabel.textContent = keyLabel ? `INVENTORY & GEAR [${keyLabel}]` : "INVENTORY & GEAR";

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

    const mountTarget = document.getElementById("rightDock") ?? document.body;
    mountTarget.appendChild(this.container);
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
        const draggingWithinBag = this.draggedSlotIndex !== null && this.draggedSlotIndex
            !== bagSlotIndex;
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
    const actionHint = isEquippedSlot
        ? "Right-click to unequip"
        : item.equipped
            ? "Click to unequip • Drag outside or Right-click to drop"
            : item.equipmentSlot
                ? "Click to equip • Drag outside or Right-click to drop"
                : item.type === "CONSUMABLE"
                    ? "Click to use • Drag outside or Right-click to drop"
                    : "Drag outside or Right-click to drop";

    this.tooltip?.show(cell, item, {actionHint});
  }

  #hideTooltip() {
    this.tooltip?.hide();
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
