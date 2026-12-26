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
    isJoined,
    onUseOrEquipSlot,
    onUnequipSlot,
    onDropSlot,
  }) {
    ensureStylesheetLoaded();

    this.sprites = spriteRegistry;
    this.isJoined = isJoined;
    this.onUseOrEquipSlot = onUseOrEquipSlot;
    this.onUnequipSlot = onUnequipSlot;
    this.onDropSlot = onDropSlot;

    this.enabled = false;
    this.capacity = 20;
    this.slotsByIndex = new Map();
    this.equippedBySlot = new Map();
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

    this.tooltip = document.createElement("div");
    this.tooltip.className = "inventory-tooltip";
    this.tooltip.textContent = "Hover an item for details.";

    const hint = document.createElement("div");
    hint.className = "inventory-hint";
    hint.textContent = "LMB: Equip/Use | RMB: Drop";

    this.container.append(
        header,
        equipLabel,
        this.equipmentGrid,
        bagLabel,
        this.bagGrid,
        this.tooltip,
        hint
    );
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
        onLeftClick: () => {
          if (equippedItem) {
            this.onUnequipSlot(slot);
          }
        },
        onRightClick: null,
      });
      this.equipmentGrid.appendChild(cell);
    }
  }

  #renderBagSlots() {
    this.bagGrid.innerHTML = "";
    for (let index = 0; index < this.capacity; index++) {
      const bagItem = this.slotsByIndex.get(index) ?? null;
      const cell = this.#createSlotCell(bagItem, "", {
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

  #createSlotCell(item, placeholderText, {onLeftClick, onRightClick}) {
    const cell = document.createElement("div");
    cell.className = "inventory-slot";

    if (!item) {
      if (placeholderText) {
        const placeholder = document.createElement("span");
        placeholder.className = "inventory-slot-placeholder";
        placeholder.textContent = placeholderText;
        cell.appendChild(placeholder);
      }
      return cell;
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

    cell.addEventListener("mouseenter", () => {
      const slotHint = item.equipmentSlot ? ` [${item.equipmentSlot}]` : "";
      this.tooltip.textContent = `${item.displayName} (${item.type})${slotHint}`;
    });

    cell.addEventListener("click", () => onLeftClick?.());
    cell.addEventListener("contextmenu", (event) => {
      event.preventDefault();
      onRightClick?.();
    });

    return cell;
  }
}
