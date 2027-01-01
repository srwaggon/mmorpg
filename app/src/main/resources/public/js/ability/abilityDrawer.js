export class AbilityDrawer {
  constructor(spriteRegistry, {
    actionBarStore,
    keybindStore,
    onOpenKeybinds,
  }) {
    this.sprites = spriteRegistry;
    this.actionBarStore = actionBarStore;
    this.keybindStore = keybindStore;
    this.onOpenKeybinds = onOpenKeybinds;

    this.enabled = false;
    this.draggedAbility = null;
    this.animatedThumbs = [];

    this.#buildDom();
    this.actionBarStore.subscribe(() => {
      if (this.enabled) this.render();
    });
    this.keybindStore.subscribe(() => {
      if (this.enabled) this.render();
    });
  }

  toggle() {
    this.enabled = !this.enabled;
    this.container.classList.toggle("is-open", this.enabled);
    if (this.enabled) {
      this.render();
    }
  }

  getDraggedAbility() {
    return this.draggedAbility;
  }

  renderAnimations(nowMs) {
    if (!this.enabled) return;
    for (const {canvas, spriteId} of this.animatedThumbs) {
      this.sprites.renderThumbnail(canvas, spriteId, {
        nowMs,
        fallbackColor: "#38bdf8",
      });
    }
  }

  render() {
    this.animatedThumbs = [];
    const keyLabel = this.keybindStore.getPrimaryLabel("toggle_abilities");
    this.titleLabel.textContent = keyLabel ? `ABILITIES [${keyLabel}]` : "ABILITIES";

    this.listContainer.innerHTML = "";
    const abilities = this.actionBarStore.getAllAbilities();
    if (abilities.length === 0) {
      const empty = document.createElement("div");
      empty.className = "ability-card-meta";
      empty.textContent = "No abilities learned yet.";
      this.listContainer.appendChild(empty);
      return;
    }

    for (const ability of abilities) {
      this.listContainer.appendChild(this.#createAbilityCard(ability));
    }
  }

  #buildDom() {
    this.container = document.createElement("aside");
    this.container.className = "ability-drawer";

    const header = document.createElement("div");
    header.className = "inventory-header";

    this.titleLabel = document.createElement("span");
    this.titleLabel.textContent = "ABILITIES [K]";

    const headerActions = document.createElement("div");
    headerActions.style.display = "flex";
    headerActions.style.gap = "4px";

    const keysBtn = document.createElement("button");
    keysBtn.type = "button";
    keysBtn.className = "action-bar-btn";
    keysBtn.textContent = "Keybinds";
    keysBtn.addEventListener("click", () => this.onOpenKeybinds?.());

    const closeBtn = document.createElement("button");
    closeBtn.type = "button";
    closeBtn.className = "inventory-close-btn";
    closeBtn.textContent = "×";
    closeBtn.addEventListener("click", () => this.toggle());

    headerActions.append(keysBtn, closeBtn);
    header.append(this.titleLabel, headerActions);

    this.listContainer = document.createElement("div");
    this.listContainer.className = "ability-list";

    const hint = document.createElement("div");
    hint.className = "inventory-hint";
    hint.textContent = "Drag active abilities onto Action Bar";

    this.container.append(header, this.listContainer, hint);
    const mountTarget = document.getElementById("rightDock") ?? document.body;
    mountTarget.appendChild(this.container);
  }

  #createAbilityCard(ability) {
    const card = document.createElement("div");
    card.className = "ability-card";
    if (ability.passive) {
      card.classList.add("is-passive");
    } else {
      card.draggable = true;
      card.addEventListener("dragstart", (event) => {
        this.draggedAbility = ability;
        if (event.dataTransfer) {
          event.dataTransfer.effectAllowed = "copy";
          event.dataTransfer.setData("text/plain", `ability:${ability.id}`);
        }
      });
      card.addEventListener("dragend", () => {
        this.draggedAbility = null;
      });
    }

    const thumb = document.createElement("canvas");
    thumb.className = "inventory-slot-thumb";
    thumb.width = 24;
    thumb.height = 24;
    const spriteId = ability.iconSpriteId ?? "icon_ability_default";
    this.sprites.renderThumbnail(thumb, spriteId, {fallbackColor: "#38bdf8"});
    this.animatedThumbs.push({canvas: thumb, spriteId});

    const info = document.createElement("div");
    info.className = "ability-card-info";

    const title = document.createElement("div");
    title.className = "ability-card-title";
    title.textContent = ability.displayName;

    const meta = document.createElement("div");
    meta.className = "ability-card-meta";
    meta.textContent = ability.passive
        ? "Passive"
        : `${ability.deliveryType} • ${(ability.cooldownMs / 1000).toFixed(1)}s CD`;

    info.append(title, meta);

    if (ability.description) {
      const desc = document.createElement("div");
      desc.className = "ability-card-meta";
      desc.textContent = ability.description;
      info.appendChild(desc);
    }

    card.append(thumb, info);
    return card;
  }
}
