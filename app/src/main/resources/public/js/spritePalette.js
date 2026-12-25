const PALETTE_STYLES = `
  .sprite-palette-drawer {
    position: fixed;
    top: 12px;
    right: 12px;
    width: 256px;
    max-height: calc(100vh - 64px);
    display: none;
    flex-direction: column;
    gap: 8px;
    padding: 10px;
    background: rgba(15, 23, 42, 0.92);
    border: 1px solid rgba(250, 204, 21, 0.45);
    border-radius: 6px;
    color: #f8fafc;
    font-family: monospace;
    font-size: 12px;
    z-index: 20;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.45);
    user-select: none;
  }
  .sprite-palette-drawer.is-open {
    display: flex;
  }
  .sprite-palette-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    color: #facc15;
    font-weight: bold;
    border-bottom: 1px solid rgba(148, 163, 184, 0.25);
    padding-bottom: 4px;
  }
  .sprite-palette-section {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
  .sprite-palette-preset-form {
    display: flex;
    flex-direction: column;
    gap: 5px;
    padding: 6px;
    background: rgba(30, 41, 59, 0.65);
    border: 1px solid rgba(148, 163, 184, 0.25);
    border-radius: 4px;
  }
  .sprite-palette-preset-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 6px;
    font-size: 11px;
  }
  .sprite-palette-input {
    flex: 1;
    min-width: 0;
    padding: 4px 6px;
    background: #0f172a;
    color: #f8fafc;
    border: 1px solid rgba(148, 163, 184, 0.4);
    border-radius: 4px;
    font-family: monospace;
    font-size: 11px;
  }
  .sprite-palette-save-btn {
    padding: 4px 8px;
    background: rgba(250, 204, 21, 0.2);
    border: 1px solid #facc15;
    border-radius: 4px;
    color: #facc15;
    font-family: monospace;
    font-size: 11px;
    font-weight: bold;
    cursor: pointer;
  }
  .sprite-palette-save-btn:hover {
    background: rgba(250, 204, 21, 0.32);
  }
  .sprite-palette-preset-list {
    display: flex;
    flex-direction: column;
    gap: 4px;
    max-height: 120px;
    overflow-y: auto;
  }
  .sprite-palette-preset-item {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 4px 6px;
    background: rgba(30, 41, 59, 0.8);
    border: 1px solid rgba(148, 163, 184, 0.25);
    border-radius: 4px;
    color: #e2e8f0;
    cursor: pointer;
    font-family: monospace;
    font-size: 11px;
  }
  .sprite-palette-preset-item:hover {
    border-color: rgba(250, 204, 21, 0.6);
  }
  .sprite-palette-preset-item.is-selected {
    border-color: #facc15;
    background: rgba(250, 204, 21, 0.18);
    color: #facc15;
    font-weight: bold;
  }
  .sprite-palette-preset-meta {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    text-align: left;
  }
  .sprite-palette-badges {
    display: flex;
    gap: 3px;
    font-size: 9px;
  }
  .sprite-palette-badge {
    padding: 1px 4px;
    border-radius: 3px;
    font-weight: bold;
  }
  .sprite-palette-badge--block {
    background: rgba(239, 68, 68, 0.35);
    color: #fca5a5;
  }
  .sprite-palette-badge--nofly {
    background: rgba(56, 189, 248, 0.3);
    color: #7dd3fc;
  }
  .sprite-palette-delete-btn {
    background: none;
    border: none;
    color: #94a3b8;
    font-family: monospace;
    font-size: 12px;
    cursor: pointer;
    padding: 0 3px;
  }
  .sprite-palette-delete-btn:hover {
    color: #f87171;
  }
  .sprite-palette-select {
    width: 100%;
    padding: 5px 6px;
    background: #1e293b;
    color: #f8fafc;
    border: 1px solid rgba(148, 163, 184, 0.4);
    border-radius: 4px;
    font-family: monospace;
    font-size: 12px;
  }
  .sprite-palette-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 6px;
    overflow-y: auto;
    padding-right: 2px;
  }
  .sprite-palette-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    padding: 6px 4px;
    background: rgba(30, 41, 59, 0.8);
    border: 1px solid rgba(148, 163, 184, 0.25);
    border-radius: 4px;
    color: #e2e8f0;
    cursor: pointer;
    font-family: monospace;
    font-size: 10px;
    text-align: center;
    word-break: break-all;
  }
  .sprite-palette-item:hover {
    border-color: rgba(250, 204, 21, 0.6);
    background: rgba(51, 65, 85, 0.9);
  }
  .sprite-palette-item.is-selected {
    border-color: #facc15;
    background: rgba(250, 204, 21, 0.18);
    color: #facc15;
    font-weight: bold;
  }
  .sprite-palette-thumb {
    width: 36px;
    height: 36px;
    image-rendering: pixelated;
    background: #0f172a;
    border: 1px solid rgba(148, 163, 184, 0.2);
  }
  .sprite-palette-thumb--small {
    width: 20px;
    height: 20px;
    flex-shrink: 0;
  }
`;

export class SpritePaletteDrawer {
  constructor(spriteRegistry, {onSelectSprite, onSelectPreset}) {
    this.spriteRegistry = spriteRegistry;
    this.onSelectSprite = onSelectSprite;
    this.onSelectPreset = onSelectPreset ?? (() => {
    });
    this.sheets = [];
    this.selectedSheetIndex = 0;
    this.selectedSpriteId = null;
    this.presets = this.#loadPresets();
    this.selectedPresetId = null;

    this.#injectStyles();
    this.#buildDom();
    this.refresh();
    this.#renderPresets();
  }

  #injectStyles() {
    if (document.getElementById("sprite-palette-styles")) {
      return;
    }
    const styleTag = document.createElement("style");
    styleTag.id = "sprite-palette-styles";
    styleTag.textContent = PALETTE_STYLES;
    document.head.appendChild(styleTag);
  }

  #buildDom() {
    this.container = document.createElement("aside");
    this.container.className = "sprite-palette-drawer";

    // --- Custom Tile Presets Section ---
    const presetHeader = document.createElement("div");
    presetHeader.className = "sprite-palette-header";
    presetHeader.textContent = "TILE PRESETS";

    const presetForm = document.createElement("div");
    presetForm.className = "sprite-palette-preset-form";

    const nameRow = document.createElement("div");
    nameRow.className = "sprite-palette-preset-row";

    this.presetNameInput = document.createElement("input");
    this.presetNameInput.type = "text";
    this.presetNameInput.className = "sprite-palette-input";
    this.presetNameInput.placeholder = "Preset name...";
    this.presetNameInput.addEventListener("keydown", (event) => {
      event.stopPropagation();
      if (event.code === "Enter") {
        this.#saveCurrentPreset();
        this.presetNameInput.blur();
      }
    });

    const saveButton = document.createElement("button");
    saveButton.type = "button";
    saveButton.className = "sprite-palette-save-btn";
    saveButton.textContent = "+ Save";
    saveButton.addEventListener("click", () => {
      this.#saveCurrentPreset();
      saveButton.blur();
    });
    nameRow.append(this.presetNameInput, saveButton);

    const flagsRow = document.createElement("div");
    flagsRow.className = "sprite-palette-preset-row";

    const blockLabel = document.createElement("label");
    this.presetBlockCheckbox = document.createElement("input");
    this.presetBlockCheckbox.type = "checkbox";
    this.presetBlockCheckbox.addEventListener("change", () => this.presetBlockCheckbox.blur());
    blockLabel.append(this.presetBlockCheckbox, " Block");

    const noFlyLabel = document.createElement("label");
    this.presetNoFlyCheckbox = document.createElement("input");
    this.presetNoFlyCheckbox.type = "checkbox";
    this.presetNoFlyCheckbox.addEventListener("change", () => this.presetNoFlyCheckbox.blur());
    noFlyLabel.append(this.presetNoFlyCheckbox, " No-Fly");

    flagsRow.append(blockLabel, noFlyLabel);
    presetForm.append(nameRow, flagsRow);

    this.presetList = document.createElement("div");
    this.presetList.className = "sprite-palette-preset-list";

    // --- Sprites Section ---
    const spriteHeader = document.createElement("div");
    spriteHeader.className = "sprite-palette-header";
    spriteHeader.textContent = "SPRITE PALETTE";

    this.sheetSelect = document.createElement("select");
    this.sheetSelect.className = "sprite-palette-select";
    this.sheetSelect.addEventListener("change", () => {
      this.selectedSheetIndex = Number(this.sheetSelect.value);
      this.#renderGrid();
      this.sheetSelect.blur();
    });

    this.grid = document.createElement("div");
    this.grid.className = "sprite-palette-grid";

    this.container.append(
        presetHeader,
        presetForm,
        this.presetList,
        spriteHeader,
        this.sheetSelect,
        this.grid
    );
    document.body.appendChild(this.container);
  }

  #loadPresets() {
    try {
      const raw = localStorage.getItem(PRESETS_STORAGE_KEY);
      const parsed = raw ? JSON.parse(raw) : [];
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }

  #persistPresets() {
    localStorage.setItem(PRESETS_STORAGE_KEY, JSON.stringify(this.presets));
  }

  #saveCurrentPreset() {
    const spriteId = this.selectedSpriteId || "grass";
    const name = this.presetNameInput.value.trim() || spriteId;
    const newPreset = {
      id: `preset-${Date.now()}`,
      name,
      spriteId,
      blocksWalking: this.presetBlockCheckbox.checked,
      blocksFlying: this.presetNoFlyCheckbox.checked,
    };

    this.presets.push(newPreset);
    this.#persistPresets();
    this.presetNameInput.value = "";
    this.selectedPresetId = newPreset.id;
    this.#renderPresets();
    this.onSelectPreset(newPreset);
  }

  syncSampledPreset(sampledPreset) {
    this.setSelectedSprite(sampledPreset.spriteId);
    this.presetBlockCheckbox.checked = Boolean(sampledPreset.blocksWalking);
    this.presetNoFlyCheckbox.checked = Boolean(sampledPreset.blocksFlying);
    this.selectedPresetId = null;
    this.#renderPresets();
  }

  #renderPresets() {
    this.presetList.innerHTML = "";
    for (const preset of this.presets) {
      const row = document.createElement("div");
      row.className = "sprite-palette-preset-item";
      if (preset.id === this.selectedPresetId) {
        row.classList.add("is-selected");
      }
      const thumb = document.createElement("canvas");
      thumb.className = "sprite-palette-thumb sprite-palette-thumb--small";
      thumb.width = 20;
      thumb.height = 20;
      this.spriteRegistry.renderThumbnail(thumb, preset.spriteId);
      const nameSpan = document.createElement("span");
      nameSpan.className = "sprite-palette-preset-meta";
      nameSpan.textContent = preset.name;
      nameSpan.title = `${preset.name} (${preset.spriteId})`;
      const badges = document.createElement("span");
      badges.className = "sprite-palette-badges";
      if (preset.blocksWalking) {
        const blockBadge = document.createElement("span");
        blockBadge.className = "sprite-palette-badge sprite-palette-badge--block";
        blockBadge.textContent = "BLK";
        badges.appendChild(blockBadge);
      }
      if (preset.blocksFlying) {
        const noFlyBadge = document.createElement("span");
        noFlyBadge.className = "sprite-palette-badge sprite-palette-badge--nofly";
        noFlyBadge.textContent = "FLY";
        badges.appendChild(noFlyBadge);
      }
      const deleteButton = document.createElement("button");
      deleteButton.type = "button";
      deleteButton.className = "sprite-palette-delete-btn";
      deleteButton.textContent = "×";
      deleteButton.title = "Delete preset";
      deleteButton.addEventListener("click", (event) => {
        event.stopPropagation();
        this.presets = this.presets.filter((candidate) => candidate.id !== preset.id);
        if (this.selectedPresetId === preset.id) {
          this.selectedPresetId = null;
        }
        this.#persistPresets();
        this.#renderPresets();
      });
      row.append(thumb, nameSpan, badges, deleteButton);
      row.addEventListener("click", () => {
        this.selectedPresetId = preset.id;
        this.setSelectedSprite(preset.spriteId);
        this.presetBlockCheckbox.checked = Boolean(preset.blocksWalking);
        this.presetNoFlyCheckbox.checked = Boolean(preset.blocksFlying);
        this.#renderPresets();
        this.onSelectPreset(preset);
      });
      this.presetList.appendChild(row);
    }
  }

  refresh() {
    const allSheets = this.spriteRegistry.getSheetsWithSprites();
    this.sheets = allSheets
        .map(({sheetName, sprites}) => ({
          sheetName,
          sprites: sprites.filter(({spriteId}) =>
              !/_(WALK|UP|DOWN|LEFT|RIGHT)(_|$)/.test(spriteId)
          ),
        }))
        .filter((sheet) => sheet.sprites.length > 0);
    this.sheetSelect.innerHTML = "";
    const allOption = document.createElement("option");
    allOption.value = "-1";
    allOption.textContent = "All Sheets";
    this.sheetSelect.appendChild(allOption);
    this.sheets.forEach((sheet, index) => {
      const option = document.createElement("option");
      option.value = String(index);
      option.textContent = `${sheet.sheetName} (${sheet.sprites.length})`;
      this.sheetSelect.appendChild(option);
    });
    this.selectedSheetIndex = -1;
    this.sheetSelect.value = "-1";
    this.#renderGrid();
  }

  setVisible(visible) {
    this.container.classList.toggle("is-open", visible);
  }

  setSelectedSprite(spriteId) {
    this.selectedSpriteId = spriteId;
    for (const button of this.grid.querySelectorAll(".sprite-palette-item")) {
      button.classList.toggle("is-selected", button.dataset.spriteId === spriteId);
    }
  }

  #renderGrid() {
    this.grid.innerHTML = "";
    const visibleSprites = this.selectedSheetIndex === -1
        ? this.sheets.flatMap((sheet) => sheet.sprites)
        : (this.sheets[this.selectedSheetIndex]?.sprites ?? []);
    for (const {spriteId} of visibleSprites) {
      const button = document.createElement("button");
      button.type = "button";
      button.className = "sprite-palette-item";
      button.dataset.spriteId = spriteId;
      if (spriteId === this.selectedSpriteId) {
        button.classList.add("is-selected");
      }
      const thumb = document.createElement("canvas");
      thumb.className = "sprite-palette-thumb";
      thumb.width = 32;
      thumb.height = 32;
      this.spriteRegistry.renderThumbnail(thumb, spriteId);
      const label = document.createElement("span");
      label.textContent = spriteId;
      button.append(thumb, label);
      button.addEventListener("click", () => {
        this.selectedPresetId = null;
        this.#renderPresets();
        this.setSelectedSprite(spriteId);
        this.onSelectSprite(spriteId);
        button.blur();
      });
      this.grid.appendChild(button);
    }
  }
}
