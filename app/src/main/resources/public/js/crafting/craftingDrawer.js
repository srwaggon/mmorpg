import {isTypingInFormField} from "../core/domUtils.js";

function ensureStylesheetLoaded() {
  if (document.getElementById("crafting-drawer-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "crafting-drawer-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("./craftingDrawer.css", import.meta.url).href;
  document.head.appendChild(link);
}

export class CraftingDrawer {
  constructor(spriteRegistry, {
    isJoined,
    onCraft,
    onCloseSession,
    onCreateRecipe,
    onEditRecipe,
  }) {
    ensureStylesheetLoaded();

    this.sprites = spriteRegistry;
    this.isJoined = isJoined;
    this.onCraft = onCraft;
    this.onCloseSession = onCloseSession;
    this.onCreateRecipe = onCreateRecipe;
    this.onEditRecipe = onEditRecipe;

    this.recipes = [];
    this.inventoryCounts = new Map();
    this.station = null;
    this.enabled = false;
    this.iconCanvases = [];

    this.#buildDom();
    this.#bindHotkeys();
  }

  setRecipes(recipes) {
    this.recipes = Array.isArray(recipes) ? recipes : [];
    this.#renderList();
  }

  syncInventory(inventoryPacket) {
    this.inventoryCounts.clear();
    for (const slot of inventoryPacket?.slots ?? []) {
      if (slot?.itemId) {
        const prev = this.inventoryCounts.get(slot.itemId) ?? 0;
        this.inventoryCounts.set(slot.itemId, prev + (slot.quantity ?? 0));
      }
    }
    if (this.enabled) {
      this.#renderList();
    }
  }

  openStation(stationPacket) {
    if (!stationPacket?.propId) {
      this.close(false);
      return;
    }
    this.station = {
      propId: stationPacket.propId,
      displayName: stationPacket.displayName || stationPacket.stationType,
      stationType: (stationPacket.stationType || "").toLowerCase(),
      tier: stationPacket.tier ?? 1,
    };
    this.enabled = true;
    this.container.classList.add("is-open");
    this.#renderList();
  }

  toggleHandCrafting() {
    if (this.enabled) {
      this.close(true);
    } else {
      this.station = null;
      this.enabled = true;
      this.container.classList.add("is-open");
      this.#renderList();
    }
  }

  close(notifyServer = true) {
    const hadStation = Boolean(this.station);
    this.enabled = false;
    this.station = null;
    this.container.classList.remove("is-open");
    if (notifyServer && hadStation) {
      this.onCloseSession?.();
    }
  }

  renderAnimations(nowMs) {
    if (!this.enabled) {
      return;
    }
    for (const {canvas, spriteId} of this.iconCanvases) {
      this.sprites.renderThumbnail(canvas, spriteId, {nowMs, fallbackColor: "#38bdf8"});
    }
  }

  #buildDom() {
    this.container = document.createElement("aside");
    this.container.className = "crafting-drawer";

    const header = document.createElement("div");
    header.className = "crafting-header";

    this.titleLabel = document.createElement("span");
    this.titleLabel.textContent = "CRAFTING [C]";

    const controls = document.createElement("div");
    controls.style.display = "flex";
    controls.style.alignItems = "center";
    controls.style.gap = "8px";

    const newBtn = document.createElement("button");
    newBtn.type = "button";
    newBtn.className = "sprite-palette-link-btn";
    newBtn.textContent = "+ New";
    newBtn.addEventListener("click", () => this.onCreateRecipe?.(this.station));

    const closeBtn = document.createElement("button");
    closeBtn.type = "button";
    closeBtn.className = "inventory-close-btn";
    closeBtn.textContent = "×";
    closeBtn.addEventListener("click", () => this.close(true));

    controls.append(newBtn, closeBtn);
    header.append(this.titleLabel, controls);

    this.listEl = document.createElement("div");
    this.listEl.className = "crafting-list";

    this.container.append(header, this.listEl);
    const mountTarget = document.getElementById("rightDock") ?? document.body;
    mountTarget.appendChild(this.container);
  }

  #bindHotkeys() {
    window.addEventListener("keydown", (event) => {
      if (isTypingInFormField(event) || !this.isJoined()) {
        return;
      }
      if (event.code === "KeyC") {
        this.toggleHandCrafting();
      } else if (event.code === "Escape" && this.enabled) {
        this.close(true);
      }
    });
  }

  #getMatchingRecipes() {
    if (!this.station) {
      return this.recipes.filter((r) => !r.requiredStationType);
    }
    return this.recipes.filter(
        (r) =>
            r.requiredStationType &&
            r.requiredStationType.toLowerCase() === this.station.stationType &&
            (r.requiredStationTier ?? 1) <= this.station.tier
    );
  }

  #renderList() {
    this.titleLabel.textContent = this.station
        ? `${this.station.displayName.toUpperCase()} (T${this.station.tier})`
        : "HAND CRAFTING [C]";

    this.listEl.innerHTML = "";
    this.iconCanvases = [];

    const matching = this.#getMatchingRecipes();
    if (matching.length === 0) {
      const empty = document.createElement("div");
      empty.className = "crafting-empty";
      empty.textContent = this.station
          ? "No recipes available for this station."
          : "No hand-crafting recipes available.";
      this.listEl.appendChild(empty);
      return;
    }

    for (const recipe of matching) {
      this.listEl.appendChild(this.#buildRecipeCard(recipe));
    }
  }

  #buildRecipeCard(recipe) {
    const card = document.createElement("div");
    card.className = "crafting-card";

    const top = document.createElement("div");
    top.className = "crafting-card-top";

    const outputInfo = document.createElement("div");
    outputInfo.className = "crafting-output-info";

    const outCanvas = document.createElement("canvas");
    outCanvas.width = 24;
    outCanvas.height = 24;
    outCanvas.className = "sprite-palette-thumb sprite-palette-thumb--small";
    this.sprites.renderThumbnail(outCanvas, recipe.outputSpriteId, {fallbackColor: "#38bdf8"});
    this.iconCanvases.push({canvas: outCanvas, spriteId: recipe.outputSpriteId});

    const qtyPrefix = recipe.outputQuantity > 1 ? `${recipe.outputQuantity}x ` : "";
    const outLabel = document.createElement("span");
    outLabel.textContent = `${qtyPrefix}${recipe.outputDisplayName}`;
    outputInfo.append(outCanvas, outLabel);

    let canCraft = true;
    const ingRow = document.createElement("div");
    ingRow.className = "crafting-ingredients";

    for (const ing of recipe.ingredients ?? []) {
      const owned = this.inventoryCounts.get(ing.itemId) ?? 0;
      const met = owned >= ing.quantity;
      if (!met) {
        canCraft = false;
      }

      const pill = document.createElement("span");
      pill.className = `crafting-ing-pill ${met ? "is-met" : "is-missing"}`;
      pill.textContent = `${ing.displayName} ${owned}/${ing.quantity}`;
      ingRow.appendChild(pill);
    }

    const actions = document.createElement("div");
    actions.style.display = "flex";
    actions.style.alignItems = "center";
    actions.style.gap = "6px";

    const editBtn = document.createElement("button");
    editBtn.type = "button";
    editBtn.className = "sprite-palette-link-btn";
    editBtn.textContent = "Edit";
    editBtn.addEventListener("click", () => this.onEditRecipe?.(recipe));

    const craftBtn = document.createElement("button");
    craftBtn.type = "button";
    craftBtn.className = "crafting-craft-btn";
    craftBtn.textContent = "Craft";
    craftBtn.disabled = !canCraft;
    craftBtn.addEventListener("click", () => {
      this.onCraft?.(recipe.id, this.station?.propId ?? null);
    });

    actions.append(editBtn, craftBtn);
    top.append(outputInfo, actions);
    card.append(top, ingRow);
    return card;
  }
}
