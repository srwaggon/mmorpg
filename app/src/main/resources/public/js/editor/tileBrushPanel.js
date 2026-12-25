import {COLLISION_RULES, LAYER_TARGETS, TOOL_MODES} from "./tileBrush.js";
import {createSegmentedControl} from "./segmentedControl.js";

const LAYER_OPTIONS = [
  {
    value: LAYER_TARGETS.NONE,
    label: "—",
    title: "Leave sprites untouched (collision-only brush)"
  },
  {
    value: LAYER_TARGETS.GROUND,
    label: "Ground",
    title: "Paint ground tile sprite"},
  {
    value: LAYER_TARGETS.OVERHEAD,
    label: "Overhead",
    title: "Paint overhead sprite drawn above actors"
  },
];

const COLLISION_OPTIONS = [
  {value: COLLISION_RULES.UNCHANGED, label: "—", title: "Leave existing flag unchanged"},
  {value: COLLISION_RULES.BLOCK, label: "Block", title: "Set tile to block movement"},
  {value: COLLISION_RULES.ALLOW, label: "Allow", title: "Clear block flag to allow movement"},
];

export class TileBrushPanel {
  constructor(spriteRegistry, editorState, presetStorage) {
    this.spriteRegistry = spriteRegistry;
    this.state = editorState;
    this.presetStorage = presetStorage;
    this.savedBrushes = this.presetStorage.loadAll();

    this.root = document.createElement("div");
    this.root.className = "sprite-palette-section";

    this.#buildDom();
    this.state.subscribe((state) => this.#syncFromState(state));
  }

  get element() {
    return this.root;
  }

  #buildDom() {
    const brushHeader = document.createElement("div");
    brushHeader.className = "sprite-palette-header";

    const brushTitle = document.createElement("span");
    brushTitle.textContent = "TILE BRUSH";

    const resetButton = document.createElement("button");
    resetButton.type = "button";
    resetButton.className = "sprite-palette-link-btn";
    resetButton.textContent = "Reset";
    resetButton.title = "Reset layer to Ground and collision rules to unchanged";
    resetButton.addEventListener("click", () => {
      this.state.resetBrushRules();
      resetButton.blur();
    });

    brushHeader.append(brushTitle, resetButton);

    const controlsCard = document.createElement("div");
    controlsCard.className = "sprite-palette-preset-form";

    this.activeSummaryRow = this.#createActiveSummaryRow();

    this.layerControl = createSegmentedControl({
      options: LAYER_OPTIONS,
      onSelect: (layerTarget) => this.state.setLayerTarget(layerTarget),
    });

    this.walkingControl = createSegmentedControl({
      options: COLLISION_OPTIONS,
      onSelect: (walkingRule) => this.state.setWalkingRule(walkingRule),
    });

    this.flyingControl = createSegmentedControl({
      options: COLLISION_OPTIONS,
      onSelect: (flyingRule) => this.state.setFlyingRule(flyingRule),
    });

    const saveRow = document.createElement("div");
    saveRow.className = "sprite-palette-preset-row";

    this.nameInput = document.createElement("input");
    this.nameInput.type = "text";
    this.nameInput.className = "sprite-palette-input";
    this.nameInput.placeholder = "Save brush as...";
    this.nameInput.addEventListener("keydown", (event) => {
      event.stopPropagation();
      if (event.code === "Enter") {
        this.#saveCurrentBrush();
        this.nameInput.blur();
      }
    });

    const saveButton = document.createElement("button");
    saveButton.type = "button";
    saveButton.className = "sprite-palette-save-btn";
    saveButton.textContent = "+ Save";
    saveButton.addEventListener("click", () => {
      this.#saveCurrentBrush();
      saveButton.blur();
    });

    saveRow.append(this.nameInput, saveButton);

    const hint = document.createElement("div");
    hint.className = "sprite-palette-hint";
    hint.textContent = "LMB: Paint | RMB: Erase | MMB: Pick";

    controlsCard.append(
        this.activeSummaryRow,
        this.#createControlRow("Layer", this.layerControl.element),
        this.#createControlRow("Walking", this.walkingControl.element),
        this.#createControlRow("Flying", this.flyingControl.element),
        saveRow,
        hint
    );

    const savedHeader = document.createElement("div");
    savedHeader.className = "sprite-palette-header";
    savedHeader.textContent = "SAVED BRUSHES";

    this.list = document.createElement("div");
    this.list.className = "sprite-palette-preset-list";

    this.root.append(brushHeader, controlsCard, savedHeader, this.list);
  }

  #createActiveSummaryRow() {
    const row = document.createElement("div");
    row.className = "sprite-palette-active-summary";

    this.activeThumb = document.createElement("canvas");
    this.activeThumb.className = "sprite-palette-thumb sprite-palette-thumb--small";
    this.activeThumb.width = 20;
    this.activeThumb.height = 20;

    this.activeLabel = document.createElement("span");
    this.activeLabel.className = "sprite-palette-preset-meta";

    this.activeBadges = document.createElement("span");
    this.activeBadges.className = "sprite-palette-badges";

    row.append(this.activeThumb, this.activeLabel, this.activeBadges);
    return row;
  }

  #createControlRow(labelText, controlElement) {
    const row = document.createElement("div");
    row.className = "sprite-palette-control-row";

    const label = document.createElement("span");
    label.className = "sprite-palette-control-label";
    label.textContent = labelText;

    row.append(label, controlElement);
    return row;
  }

  #syncFromState(state) {
    const isPaintMode = state.toolMode === TOOL_MODES.PAINT;
    this.root.hidden = !isPaintMode;

    this.#syncActiveSummary(state.brush);
    this.layerControl.setValue(state.brush.layerTarget);
    this.walkingControl.setValue(state.brush.walkingRule);
    this.flyingControl.setValue(state.brush.flyingRule);
    this.#renderSavedList();
  }

  #syncActiveSummary(brush) {
    const thumbContext = this.activeThumb.getContext("2d");
    thumbContext.clearRect(0, 0, this.activeThumb.width, this.activeThumb.height);

    if (brush.layerTarget === LAYER_TARGETS.NONE) {
      this.activeLabel.textContent = "Collision Only";
    } else {
      this.spriteRegistry.renderThumbnail(this.activeThumb, brush.spriteId);
      this.activeLabel.textContent = brush.spriteId;
    }

    this.activeBadges.replaceChildren(...this.#createBadges(brush).childNodes);
  }

  #saveCurrentBrush() {
    const {brushes, createdBrush} = this.presetStorage.add({
      name: this.nameInput.value,
      brush: this.state.brush,
    });
    this.savedBrushes = brushes;
    this.nameInput.value = "";
    this.state.applySavedBrush(createdBrush);
  }

  #renderSavedList() {
    this.list.innerHTML = "";
    this.savedThumbEntries = [];
    for (const savedBrush of this.savedBrushes) {
      this.list.appendChild(this.#createSavedBrushRow(savedBrush));
    }
  }

  #createSavedBrushRow(savedBrush) {
    const row = document.createElement("div");
    row.className = "sprite-palette-preset-item";
    if (savedBrush.id === this.state.selectedSavedBrushId) {
      row.classList.add("is-selected");
    }

    const thumb = document.createElement("canvas");
    thumb.className = "sprite-palette-thumb sprite-palette-thumb--small";
    thumb.width = 20;
    thumb.height = 20;
    if (savedBrush.layerTarget !== LAYER_TARGETS.NONE) {
      this.spriteRegistry.renderThumbnail(thumb, savedBrush.spriteId);
      this.savedThumbEntries.push({thumb, spriteId: savedBrush.spriteId});
    }

    const nameSpan = document.createElement("span");
    nameSpan.className = "sprite-palette-preset-meta";
    nameSpan.textContent = savedBrush.name;
    nameSpan.title = `${savedBrush.name} (${savedBrush.layerTarget})`;

    const badges = this.#createBadges(savedBrush);

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.className = "sprite-palette-delete-btn";
    deleteButton.textContent = "×";
    deleteButton.title = "Delete saved brush";
    deleteButton.addEventListener("click", (event) => {
      event.stopPropagation();
      this.savedBrushes = this.presetStorage.remove(savedBrush.id);
      this.#renderSavedList();
    });

    row.append(thumb, nameSpan, badges, deleteButton);
    row.addEventListener("click", () => this.state.applySavedBrush(savedBrush));
    return row;
  }

  #createBadges(brush) {
    const badges = document.createElement("span");
    badges.className = "sprite-palette-badges";

    if (brush.layerTarget === LAYER_TARGETS.OVERHEAD) {
      badges.appendChild(this.#makeBadge("OVH", "sprite-palette-badge--overhead"));
    } else if (brush.layerTarget === LAYER_TARGETS.NONE) {
      badges.appendChild(this.#makeBadge("COL", "sprite-palette-badge--neutral"));
    }

    if (brush.walkingRule === COLLISION_RULES.BLOCK) {
      badges.appendChild(this.#makeBadge("BLK", "sprite-palette-badge--block"));
    } else if (brush.walkingRule === COLLISION_RULES.ALLOW) {
      badges.appendChild(this.#makeBadge("WLK", "sprite-palette-badge--allow"));
    }

    if (brush.flyingRule === COLLISION_RULES.BLOCK) {
      badges.appendChild(this.#makeBadge("NO-FLY", "sprite-palette-badge--nofly"));
    } else if (brush.flyingRule === COLLISION_RULES.ALLOW) {
      badges.appendChild(this.#makeBadge("FLY", "sprite-palette-badge--allow"));
    }

    return badges;
  }

  #makeBadge(text, variantClass) {
    const badge = document.createElement("span");
    badge.className = `sprite-palette-badge ${variantClass}`;
    badge.textContent = text;
    return badge;
  }

  renderAnimations(nowMs) {
    if (this.root.hidden) {
      return;
    }
    if (this.state.brush.layerTarget !== LAYER_TARGETS.NONE) {
      this.spriteRegistry.renderThumbnail(this.activeThumb, this.state.brush.spriteId, {nowMs});
    }
    for (const {thumb, spriteId} of this.savedThumbEntries) {
      this.spriteRegistry.renderThumbnail(thumb, spriteId, {nowMs});
    }
  }

}
