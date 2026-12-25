import {TOOL_MODES} from "./tileBrush.js";

function createLabeledInput({labelText, inputType, placeholder, onInput}) {
  const field = document.createElement("label");
  field.className = "sprite-palette-field";

  const caption = document.createElement("span");
  caption.className = "sprite-palette-field-label";
  caption.textContent = labelText;

  const input = document.createElement("input");
  input.type = inputType;
  input.className = "sprite-palette-input";
  if (placeholder) {
    input.placeholder = placeholder;
  }

  input.addEventListener("keydown", (event) => {
    event.stopPropagation();
    if (event.code === "Enter") {
      input.blur();
    }
  });

  input.addEventListener("input", () => onInput(input.value));

  field.append(caption, input);
  return {field, input};
}

export class WarpConfigPanel {
  constructor(editorState) {
    this.state = editorState;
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
    header.textContent = "WARP DESTINATION";

    const form = document.createElement("div");
    form.className = "sprite-palette-preset-form";

    const mapField = createLabeledInput({
      labelText: "Target Map",
      inputType: "text",
      placeholder: "overworld",
      onInput: (value) => this.state.updateWarpDestination({targetMapId: value}),
    });
    this.mapInput = mapField.input;

    const coordinatesRow = document.createElement("div");
    coordinatesRow.className = "sprite-palette-preset-row";

    const tileXField = createLabeledInput({
      labelText: "Target X",
      inputType: "number",
      placeholder: "0",
      onInput: (value) => {
        const parsed = value === "" ? NaN : Number(value);
        this.state.updateWarpDestination({targetTileX: parsed});
      },
    });
    this.tileXInput = tileXField.input;

    const tileYField = createLabeledInput({
      labelText: "Target Y",
      inputType: "number",
      placeholder: "0",
      onInput: (value) => {
        const parsed = value === "" ? NaN : Number(value);
        this.state.updateWarpDestination({targetTileY: parsed});
      },
    });
    this.tileYInput = tileYField.input;

    coordinatesRow.append(tileXField.field, tileYField.field);

    const hint = document.createElement("div");
    hint.className = "sprite-palette-hint";
    hint.textContent = "LMB: Stamp | RMB: Clear | MMB/Alt+LMB: Pick";

    form.append(mapField.field, coordinatesRow, hint);
    this.root.append(header, form);
  }

  #syncFromState(state) {
    const isWarpMode = state.toolMode === TOOL_MODES.WARP;
    this.root.hidden = !isWarpMode;

    const {targetMapId, targetTileX, targetTileY} = state.warpDestination;
    if (document.activeElement !== this.mapInput) {
      this.mapInput.value = targetMapId ?? "";
    }
    if (document.activeElement !== this.tileXInput) {
      this.tileXInput.value = Number.isFinite(targetTileX) ? String(targetTileX) : "";
    }
    if (document.activeElement !== this.tileYInput) {
      this.tileYInput.value = Number.isFinite(targetTileY) ? String(targetTileY) : "";
    }
  }
}
