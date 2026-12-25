import {TOOL_MODES, WARP_ADDRESS_MODES} from "./tileBrush.js";
import {createSegmentedControl} from "./segmentedControl.js";

const ADDRESS_MODE_OPTIONS = [
  {
    value: WARP_ADDRESS_MODES.WORLD,
    label: "World",
    title: "Target a world grid coordinate (auto-creates if missing)"
  },
  {
    value: WARP_ADDRESS_MODES.MAP_ID,
    label: "Map ID",
    title: "Target a specific map by its exact map ID"
  },
];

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

function parseNumberOrNaN(rawValue) {
  return rawValue === "" ? NaN : Number(rawValue);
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

    this.addressModeControl = createSegmentedControl({
      options: ADDRESS_MODE_OPTIONS,
      onSelect: (addressMode) => this.state.setWarpAddressMode(addressMode),
    });

    this.worldSection = document.createElement("div");
    this.worldSection.className = "sprite-palette-section";

    const worldField = createLabeledInput({
      labelText: "World",
      inputType: "text",
      placeholder: "overworld",
      onInput: (value) => this.state.updateWarpDestination({worldId: value}),
    });
    this.worldInput = worldField.input;

    const mapCoordinateRow = document.createElement("div");
    mapCoordinateRow.className = "sprite-palette-preset-row";

    const worldXField = createLabeledInput({
      labelText: "Map X",
      inputType: "number",
      placeholder: "0",
      onInput: (value) => this.state.updateWarpDestination({worldX: parseNumberOrNaN(value)}),
    });
    this.worldXInput = worldXField.input;

    const worldYField = createLabeledInput({
      labelText: "Map Y",
      inputType: "number",
      placeholder: "0",
      onInput: (value) => this.state.updateWarpDestination({worldY: parseNumberOrNaN(value)}),
    });
    this.worldYInput = worldYField.input;

    mapCoordinateRow.append(worldXField.field, worldYField.field);
    this.worldSection.append(worldField.field, mapCoordinateRow);

    const mapIdField = createLabeledInput({
      labelText: "Map ID",
      inputType: "text",
      placeholder: "starter_town",
      onInput: (value) => this.state.updateWarpDestination({targetMapId: value}),
    });
    this.mapIdField = mapIdField.field;
    this.mapIdInput = mapIdField.input;

    const tileCoordinateRow = document.createElement("div");
    tileCoordinateRow.className = "sprite-palette-preset-row";

    const tileXField = createLabeledInput({
      labelText: "Tile X",
      inputType: "number",
      placeholder: "0",
      onInput: (value) => this.state.updateWarpDestination({targetTileX: parseNumberOrNaN(value)}),
    });
    this.tileXInput = tileXField.input;

    const tileYField = createLabeledInput({
      labelText: "Tile Y",
      inputType: "number",
      placeholder: "0",
      onInput: (value) => this.state.updateWarpDestination({targetTileY: parseNumberOrNaN(value)}),
    });
    this.tileYInput = tileYField.input;

    tileCoordinateRow.append(tileXField.field, tileYField.field);

    const hint = document.createElement("div");
    hint.className = "sprite-palette-hint";
    hint.textContent = "LMB: Stamp | RMB: Clear | MMB/Alt+LMB: Pick";

    form.append(
        this.addressModeControl.element,
        this.worldSection,
        this.mapIdField,
        tileCoordinateRow,
        hint
    );
    this.root.append(header, form);
  }

  #syncFromState(state) {
    this.root.hidden = state.toolMode !== TOOL_MODES.WARP;

    const {
      addressMode,
      worldId,
      worldX,
      worldY,
      targetMapId,
      targetTileX,
      targetTileY,
    } = state.warpDestination;

    const isMapIdMode = addressMode === WARP_ADDRESS_MODES.MAP_ID;
    this.addressModeControl.setValue(addressMode);
    this.worldSection.hidden = isMapIdMode;
    this.mapIdField.hidden = !isMapIdMode;

    if (document.activeElement !== this.worldInput) {
      this.worldInput.value = worldId ?? "";
    }
    if (document.activeElement !== this.worldXInput) {
      this.worldXInput.value = Number.isFinite(worldX) ? String(worldX) : "";
    }
    if (document.activeElement !== this.worldYInput) {
      this.worldYInput.value = Number.isFinite(worldY) ? String(worldY) : "";
    }
    if (document.activeElement !== this.mapIdInput) {
      this.mapIdInput.value = targetMapId ?? "";
    }
    if (document.activeElement !== this.tileXInput) {
      this.tileXInput.value = Number.isFinite(targetTileX) ? String(targetTileX) : "";
    }
    if (document.activeElement !== this.tileYInput) {
      this.tileYInput.value = Number.isFinite(targetTileY) ? String(targetTileY) : "";
    }
  }
}
