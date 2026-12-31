import {TOOL_MODES} from "./tileBrush.js";

export class PropConfigPanel {
  constructor(
      spriteRegistry,
      editorState,
      {
        onCreateDefinition,
        onEditDefinition,
        onCloneDefinition
      } = {}) {
    this.sprites = spriteRegistry;
    this.state = editorState;
    this.onCreateDefinition = onCreateDefinition;
    this.onEditDefinition = onEditDefinition;
    this.onCloneDefinition = onCloneDefinition;
    this.previewSpriteId = null;

    this.root = document.createElement("div");
    this.root.className = "sprite-palette-section";

    this.#buildDom();
    this.state.subscribe((state) => this.#syncFromState(state));
  }

  get element() {
    return this.root;
  }

  #buildDom() {
    const header = document.createElement("div");
    header.className = "sprite-palette-header";

    const title = document.createElement("span");
    title.textContent = "PROP PLACEMENT";

    const actions = document.createElement("div");
    actions.style.display = "flex";
    actions.style.gap = "6px";

    const newBtn = document.createElement("button");
    newBtn.type = "button";
    newBtn.className = "sprite-palette-link-btn";
    newBtn.textContent = "+ New";
    newBtn.addEventListener("click", () => this.onCreateDefinition?.());

    this.editBtn = document.createElement("button");
    this.editBtn.type = "button";
    this.editBtn.className = "sprite-palette-link-btn";
    this.editBtn.textContent = "Edit";
    this.editBtn.addEventListener("click", () => {
      const selected = this.#getSelectedDefinition();
      if (selected) {
        this.onEditDefinition?.(selected);
      }
    });

    this.cloneBtn = document.createElement("button");
    this.cloneBtn.type = "button";
    this.cloneBtn.className = "sprite-palette-link-btn";
    this.cloneBtn.textContent = "Clone";
    this.cloneBtn.addEventListener("click", () => {
      const selected = this.#getSelectedDefinition();
      if (selected) {
        this.onCloneDefinition?.(selected);
      }
    });

    actions.append(newBtn, this.editBtn, this.cloneBtn);
    header.append(title, actions);

    const selectRow = document.createElement("div");
    selectRow.className = "sprite-palette-active-summary";

    this.previewCanvas = document.createElement("canvas");
    this.previewCanvas.className = "sprite-palette-thumb sprite-palette-thumb--small";
    this.previewCanvas.width = 24;
    this.previewCanvas.height = 24;

    this.definitionSelect = document.createElement("select");
    this.definitionSelect.className = "sprite-palette-select";
    this.definitionSelect.addEventListener("change", () => {
      this.state.selectPropDefinition(this.definitionSelect.value);
      this.definitionSelect.blur();
    });

    selectRow.append(this.previewCanvas, this.definitionSelect);

    const textField = document.createElement("div");
    textField.className = "sprite-palette-field";

    const textLabel = document.createElement("label");
    textLabel.className = "sprite-palette-field-label";
    textLabel.textContent = "Custom Sign Text (Optional)";

    this.customTextInput = document.createElement("input");
    this.customTextInput.type = "text";
    this.customTextInput.className = "sprite-palette-input";
    this.customTextInput.placeholder = "Overrides default sign text...";
    this.customTextInput.addEventListener("input", () => {
      this.state.setPropCustomText(this.customTextInput.value);
    });

    textField.append(textLabel, this.customTextInput);

    const snapRow = document.createElement("label");
    snapRow.className = "sprite-palette-control-row";

    this.snapCheckbox = document.createElement("input");
    this.snapCheckbox.type = "checkbox";
    this.snapCheckbox.checked = true;
    this.snapCheckbox.addEventListener("change", () => {
      this.state.setPropSnapToGrid(this.snapCheckbox.checked);
    });

    const snapText = document.createElement("span");
    snapText.textContent = "Snap to tile grid (Hold Shift for free)";
    snapRow.append(this.snapCheckbox, snapText);

    const hint = document.createElement("div");
    hint.className = "sprite-palette-hint";
    hint.textContent = "LMB: Place Prop • RMB: Remove Prop";

    this.root.append(header, selectRow, textField, snapRow, hint);
  }

  #getSelectedDefinition() {
    const selectedId = this.state.propSelection.definitionId;
    return (this.state.propDefinitions ?? []).find((def) => def.id === selectedId) ?? null;
  }

  #syncFromState(state) {
    this.root.hidden = state.toolMode !== TOOL_MODES.PROP;

    const definitions = [...(state.propDefinitions ?? [])].sort((a, b) =>
        (a.displayName ?? a.id).localeCompare(b.displayName ?? b.id)
    );

    this.definitionSelect.innerHTML = "";
    for (const def of definitions) {
      const option = document.createElement("option");
      option.value = def.id;
      option.textContent = `${def.displayName} (${def.id})`;
      this.definitionSelect.appendChild(option);
    }

    const selectedId = state.propSelection.definitionId;
    this.definitionSelect.value = selectedId;
    this.customTextInput.value = state.propSelection.customText ?? "";
    this.snapCheckbox.checked = Boolean(state.propSelection.snapToGrid);

    const selectedDef = this.#getSelectedDefinition();
    this.editBtn.disabled = !selectedDef;
    this.cloneBtn.disabled = !selectedDef;
    this.previewSpriteId = selectedDef?.spriteId ?? null;
    if (this.previewSpriteId) {
      this.sprites.renderThumbnail(this.previewCanvas, this.previewSpriteId, {
        fallbackColor: "#22c55e",
      });
    }
  }

  renderAnimations(nowMs) {
    if (this.root.hidden || !this.previewSpriteId) {
      return;
    }
    this.sprites.renderThumbnail(this.previewCanvas, this.previewSpriteId, {
      nowMs,
      fallbackColor: "#22c55e",
    });
  }
}
