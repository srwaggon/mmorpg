function ensureContainerStylesheetLoaded() {
  if (document.getElementById("container-drawer-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "container-drawer-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("./container.css", import.meta.url).href;
  document.head.appendChild(link);
}

export class ContainerDrawer {
  constructor(spriteRegistry, {
    getDraggedPlayerSlot,
    consumeDraggedPlayerSlot,
    onCloseSession,
    onSetAutoRelock,
    onTransferItem,
    tooltip
  }) {
    ensureContainerStylesheetLoaded();

    this.sprites = spriteRegistry;
    this.getDraggedPlayerSlot = getDraggedPlayerSlot;
    this.consumeDraggedPlayerSlot = consumeDraggedPlayerSlot;
    this.onCloseSession = onCloseSession;
    this.onSetAutoRelock = onSetAutoRelock;
    this.onTransferItem = onTransferItem;
    this.tooltip = tooltip;

    this.propId = null;
    this.displayName = "Container";
    this.allowDeposits = false;
    this.capacity = 0;
    this.slotsByIndex = new Map();
    this.draggedContainerSlotIndex = null;
    this.animatedThumbs = [];

    this.#buildDom();
    this.#bindEscapeKey();
  }

  isOpen() {
    return this.propId !== null;
  }

  canAcceptDeposits() {
    return this.isOpen() && this.allowDeposits;
  }

  setState(containerPacket) {
    this.propId = containerPacket.propId;
    this.displayName = containerPacket.displayName || "Container";
    this.allowDeposits = Boolean(containerPacket.allowDeposits);
    this.capacity = containerPacket.capacity ?? 0;
    this.ownerControls.hidden = !containerPacket.canConfigureAutoRelock;
    this.autoRelockCheckbox.checked = Boolean(containerPacket.autoRelockEnabled);

    this.slotsByIndex.clear();
    for (const slotItem of containerPacket.slots ?? []) {
      this.slotsByIndex.set(slotItem.slotIndex, slotItem);
    }

    this.titleLabel.textContent = this.displayName.toUpperCase();
    this.modeBadge.textContent = this.allowDeposits ? "Storage" : "Loot Only";
    this.modeBadge.classList.toggle("is-loot-only", !this.allowDeposits);
    this.container.classList.add("is-open");
    this.render();
  }

  close(notifyServer = true) {
    if (!this.isOpen()) {
      return;
    }
    this.propId = null;
    this.slotsByIndex.clear();
    this.draggedContainerSlotIndex = null;
    this.container.classList.remove("is-open");
    if (notifyServer) {
      this.onCloseSession?.();
    }
    this.tooltip?.hide();
  }

  renderAnimations(nowMs) {
    if (!this.isOpen()) {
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
    this.grid.innerHTML = "";
    for (let index = 0; index < this.capacity; index += 1) {
      const slotItem = this.slotsByIndex.get(index) ?? null;
      this.grid.appendChild(this.#createSlotCell(slotItem, index));
    }
    this.tooltip?.hide();
  }

  #buildDom() {
    this.container = document.createElement("aside");
    this.container.className = "container-drawer";

    const header = document.createElement("div");
    header.className = "container-header";

    const titleGroup = document.createElement("div");
    titleGroup.className = "container-title-group";

    this.titleLabel = document.createElement("span");
    this.titleLabel.textContent = "CONTAINER";

    this.modeBadge = document.createElement("span");
    this.modeBadge.className = "container-mode-badge";

    titleGroup.append(this.titleLabel, this.modeBadge);

    const closeButton = document.createElement("button");
    closeButton.type = "button";
    closeButton.className = "inventory-close-btn";
    closeButton.textContent = "×";
    closeButton.addEventListener("click", () => this.close(true));

    header.append(titleGroup, closeButton);

    this.grid = document.createElement("div");
    this.grid.className = "inventory-bag-grid";

    const hint = document.createElement("div");
    hint.className = "inventory-hint";
    hint.textContent = "RMB: Take | Drag: Move • Esc: Close";

    this.#buildOwnerControls();

    this.container.append(header, this.ownerControls, this.grid, hint);
    const mountTarget = document.getElementById("rightDock") ?? document.body;
    mountTarget.appendChild(this.container);
  }

  #buildOwnerControls() {
    this.ownerControls = document.createElement("label");
    this.ownerControls.className = "container-owner-controls";
    this.ownerControls.hidden = true;

    this.autoRelockCheckbox = document.createElement("input");
    this.autoRelockCheckbox.type = "checkbox";
    this.autoRelockCheckbox.addEventListener("change", () => {
      if (this.propId) {
        this.onSetAutoRelock?.(this.propId, this.autoRelockCheckbox.checked);
      }
    });

    const autoRelockLabel = document.createElement("span");
    autoRelockLabel.textContent = "Auto-Relock on Close";
    this.ownerControls.append(this.autoRelockCheckbox, autoRelockLabel);
  }

  #bindEscapeKey() {
    window.addEventListener("keydown", (keyboardEvent) => {
      if (keyboardEvent.code === "Escape" && this.isOpen()) {
        this.close(true);
      }
    });
  }

  #createSlotCell(item, slotIndex) {
    const cell = document.createElement("div");
    cell.className = "inventory-slot";

    cell.addEventListener("dragover", (event) => {
      const draggingContainer = this.draggedContainerSlotIndex !== null
          && this.draggedContainerSlotIndex !== slotIndex;
      const draggingPlayer = this.canAcceptDeposits() && this.getDraggedPlayerSlot?.() !== null;
      if (draggingContainer || draggingPlayer) {
        event.preventDefault();
        cell.classList.add("is-drag-over");
      }
    });

    cell.addEventListener("dragleave", () => {
      cell.classList.remove("is-drag-over");
    });

    cell.addEventListener("drop", (event) => {
      event.preventDefault();
      cell.classList.remove("is-drag-over");

      if (this.draggedContainerSlotIndex !== null) {
        const fromSlot = this.draggedContainerSlotIndex;
        this.draggedContainerSlotIndex = null;
        if (fromSlot === slotIndex) {
          return;
        }
        const sourceItem = this.slotsByIndex.get(fromSlot) ?? null;
        const splitQty = (event.shiftKey && sourceItem && sourceItem.quantity > 1)
            ? Math.floor(sourceItem.quantity / 2)
            : null;
        this.onTransferItem?.(this.propId, "WITHIN_CONTAINER", fromSlot, slotIndex, splitQty);
        return;
      }

      if (this.canAcceptDeposits()) {
        const draggedPlayer = this.consumeDraggedPlayerSlot?.();
        if (draggedPlayer) {
          const splitQty = (event.shiftKey && draggedPlayer.item.quantity > 1)
              ? Math.floor(draggedPlayer.item.quantity / 2)
              : null;
          this.onTransferItem?.(
              this.propId,
              "PLAYER_TO_CONTAINER",
              draggedPlayer.slotIndex,
              slotIndex,
              splitQty
          );
        }
      }
    });

    if (!item) {
      return cell;
    }

    cell.classList.add("has-item");
    cell.draggable = true;

    cell.addEventListener("mouseenter", () => {
      this.tooltip?.show(cell, item, {
        actionHint: "Right-click to take • Drag to backpack",
      });
    });

    cell.addEventListener("mouseleave", () => {
      this.tooltip?.hide();
    });

    cell.addEventListener("dragstart", (event) => {
      this.draggedContainerSlotIndex = slotIndex;
      cell.classList.add("is-dragging");
      if (event.dataTransfer) {
        event.dataTransfer.effectAllowed = "copyMove";
        event.dataTransfer.setData("text/plain", String(slotIndex));
      }
      this.tooltip?.hide();
    });

    cell.addEventListener("dragend", () => {
      this.draggedContainerSlotIndex = null;
      cell.classList.remove("is-dragging");
    });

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

    cell.addEventListener("contextmenu", (event) => {
      event.preventDefault();
      this.onTransferItem?.(this.propId, "CONTAINER_TO_PLAYER", slotIndex, null, null);
    });

    return cell;
  }

  isDraggingItem() {
    return this.draggedContainerSlotIndex !== null;
  }

  consumeDraggedSlot() {
    const slotIndex = this.draggedContainerSlotIndex;
    this.draggedContainerSlotIndex = null;
    if (slotIndex === null) {
      return null;
    }
    const item = this.slotsByIndex.get(slotIndex) ?? null;
    return item ? {slotIndex, item} : null;
  }
}
