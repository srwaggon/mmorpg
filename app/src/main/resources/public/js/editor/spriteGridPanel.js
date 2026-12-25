import {LAYER_TARGETS, TOOL_MODES} from "./tileBrush.js";

const DIRECTIONAL_OR_WALK_SUFFIX = /_(WALK|UP|DOWN|LEFT|RIGHT)(_|$)/;

export class SpriteGridPanel {
  constructor(spriteRegistry, editorState) {
    this.spriteRegistry = spriteRegistry;
    this.state = editorState;
    this.sheets = [];
    this.selectedSheetIndex = -1;

    this.root = document.createElement("div");
    this.root.className = "sprite-palette-section sprite-palette-section--grow";

    this.#buildDom();
    this.refresh();
    this.state.subscribe((state) => this.#syncFromState(state));
  }

  get element() {
    return this.root;
  }

  #buildDom() {
    const header = document.createElement("div");
    header.className = "sprite-palette-header";
    header.textContent = "SPRITE PALETTE";

    this.sheetSelect = document.createElement("select");
    this.sheetSelect.className = "sprite-palette-select";
    this.sheetSelect.addEventListener("change", () => {
      this.selectedSheetIndex = Number(this.sheetSelect.value);
      this.#renderGrid();
      this.sheetSelect.blur();
    });

    this.grid = document.createElement("div");
    this.grid.className = "sprite-palette-grid";

    this.root.append(header, this.sheetSelect, this.grid);
  }

  refresh() {
    this.sheets = this.spriteRegistry
        .getSheetsWithSprites()
        .map(({sheetName, sprites}) => ({
          sheetName,
          sprites: sprites.filter(({spriteId}) => !DIRECTIONAL_OR_WALK_SUFFIX.test(spriteId)),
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

  #syncFromState(state) {
    this.root.hidden = state.toolMode !== TOOL_MODES.PAINT;
    this.grid.classList.toggle("is-dimmed", state.brush.layerTarget === LAYER_TARGETS.NONE);

    const selectedSpriteId = state.brush.spriteId;
    for (const button of this.grid.querySelectorAll(".sprite-palette-item")) {
      button.classList.toggle("is-selected", button.dataset.spriteId === selectedSpriteId);
    }
  }

  #renderGrid() {
    this.grid.innerHTML = "";
    this.thumbnailEntries = [];

    const visibleSprites = this.selectedSheetIndex === -1
        ? this.sheets.flatMap((sheet) => sheet.sprites)
        : (this.sheets[this.selectedSheetIndex]?.sprites ?? []);

    for (const {spriteId} of visibleSprites) {
      const button = document.createElement("button");
      button.type = "button";
      button.className = "sprite-palette-item";
      button.dataset.spriteId = spriteId;
      if (spriteId === this.state.brush.spriteId) {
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
        this.state.selectSprite(spriteId);
        button.blur();
      });

      this.thumbnailEntries.push({thumb, spriteId});

      this.grid.appendChild(button);
    }
  }

  renderAnimations(nowMs) {
    if (this.root.hidden) {
      return;
    }
    for (const {thumb, spriteId} of this.thumbnailEntries) {
      this.spriteRegistry.renderThumbnail(thumb, spriteId, {nowMs});
    }
  }

}
