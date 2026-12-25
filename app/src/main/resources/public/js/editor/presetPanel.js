export class PresetPanel {
  constructor(spriteRegistry, editorState, presetStorage) {
    this.spriteRegistry = spriteRegistry;
    this.state = editorState;
    this.presetStorage = presetStorage;
    this.presets = this.presetStorage.loadAll();

    this.element = document.createDocumentFragment();
    this.#buildDom();
    this.state.subscribe((state) => this.#syncFromState(state));
  }

  #buildDom() {
    const header = document.createElement("div");
    header.className = "sprite-palette-header";
    header.textContent = "TILE PRESETS";

    const form = document.createElement("div");
    form.className = "sprite-palette-preset-form";

    const nameRow = document.createElement("div");
    nameRow.className = "sprite-palette-preset-row";

    this.nameInput = document.createElement("input");
    this.nameInput.type = "text";
    this.nameInput.className = "sprite-palette-input";
    this.nameInput.placeholder = "Preset name...";
    this.nameInput.addEventListener("keydown", (event) => {
      event.stopPropagation();
      if (event.code === "Enter") {
        this.#saveCurrentPreset();
        this.nameInput.blur();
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
    nameRow.append(this.nameInput, saveButton);

    const flagsRow = document.createElement("div");
    flagsRow.className = "sprite-palette-preset-row";

    const blockLabel = document.createElement("label");
    this.blockCheckbox = document.createElement("input");
    this.blockCheckbox.type = "checkbox";
    this.blockCheckbox.addEventListener("change", () => this.blockCheckbox.blur());
    blockLabel.append(this.blockCheckbox, " Block");

    const noFlyLabel = document.createElement("label");
    this.noFlyCheckbox = document.createElement("input");
    this.noFlyCheckbox.type = "checkbox";
    this.noFlyCheckbox.addEventListener("change", () => this.noFlyCheckbox.blur());
    noFlyLabel.append(this.noFlyCheckbox, " No-Fly");

    const overheadLabel = document.createElement("label");
    this.overheadCheckbox = document.createElement("input");
    this.overheadCheckbox.type = "checkbox";
    this.overheadCheckbox.addEventListener("change", () => this.overheadCheckbox.blur());
    overheadLabel.append(this.overheadCheckbox, " Over");

    flagsRow.append(blockLabel, noFlyLabel);
    form.append(nameRow, flagsRow);

    this.list = document.createElement("div");
    this.list.className = "sprite-palette-preset-list";

    this.element.append(header, form, this.list);
  }

  #syncFromState(state) {
    if (state.activeBrush.mode === "preset") {
      this.blockCheckbox.checked = Boolean(state.activePreset.blocksWalking);
      this.noFlyCheckbox.checked = Boolean(state.activePreset.blocksFlying);
      this.overheadCheckbox.checked = Boolean(state.activePreset.foregroundSpriteId && !state.activePreset.spriteId);
    } else if (state.activeBrush.mode === "foreground") {
      this.overheadCheckbox.checked = true;
    }
    this.#renderList();
  }

  #saveCurrentPreset() {
    const selectedSprite = this.state.selectedSpriteId || "grass";
    const isOverhead = this.overheadCheckbox.checked;
    const {presets, createdPreset} = this.presetStorage.add({
      name: this.nameInput.value,
      spriteId: isOverhead ? null : selectedSprite,
      foregroundSpriteId: isOverhead ? selectedSprite : null,
      blocksWalking: this.blockCheckbox.checked,
      blocksFlying: this.noFlyCheckbox.checked,
    });
    this.presets = presets;
    this.nameInput.value = "";
    this.state.selectPreset(createdPreset);
  }

  #renderList() {
    this.list.innerHTML = "";
    for (const preset of this.presets) {
      this.list.appendChild(this.#createPresetRow(preset));
    }
  }

  #createPresetRow(preset) {
    const row = document.createElement("div");
    row.className = "sprite-palette-preset-item";
    if (preset.id === this.state.selectedPresetId) {
      row.classList.add("is-selected");
    }

    const thumb = document.createElement("canvas");
    thumb.className = "sprite-palette-thumb sprite-palette-thumb--small";
    thumb.width = 20;
    thumb.height = 20;
    this.spriteRegistry.renderThumbnail(thumb, preset.spriteId);

    const previewSpriteId = preset.foregroundSpriteId || preset.spriteId;
    this.spriteRegistry.renderThumbnail(thumb, previewSpriteId);

    const nameSpan = document.createElement("span");
    nameSpan.className = "sprite-palette-preset-meta";
    nameSpan.textContent = preset.name;
    nameSpan.title = `${preset.name} (${previewSpriteId})`;

    const badges = this.#createBadges(preset);

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.className = "sprite-palette-delete-btn";
    deleteButton.textContent = "×";
    deleteButton.title = "Delete preset";
    deleteButton.addEventListener("click", (event) => {
      event.stopPropagation();
      this.presets = this.presetStorage.remove(preset.id);
      if (this.state.selectedPresetId === preset.id) {
        this.state.selectSprite(this.state.selectedSpriteId);
      } else {
        this.#renderList();
      }
    });

    row.append(thumb, nameSpan, badges, deleteButton);
    row.addEventListener("click", () => this.state.selectPreset(preset));
    return row;
  }

  #createBadges(preset) {
    const badges = document.createElement("span");
    badges.className = "sprite-palette-badges";

    if (preset.foregroundSpriteId) {
      const badge = document.createElement("span");
      badge.className = "sprite-palette-badge sprite-palette-badge--overhead";
      badge.textContent = "OVH";
      badges.appendChild(badge);
    }

    if (preset.blocksWalking) {
      const badge = document.createElement("span");
      badge.className = "sprite-palette-badge sprite-palette-badge--block";
      badge.textContent = "BLK";
      badges.appendChild(badge);
    }

    if (preset.blocksFlying) {
      const badge = document.createElement("span");
      badge.className = "sprite-palette-badge sprite-palette-badge--nofly";
      badge.textContent = "FLY";
      badges.appendChild(badge);
    }
    return badges;
  }
}
