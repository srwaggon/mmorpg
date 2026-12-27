import {LAYER_TARGETS, TOOL_MODES} from "./tileBrush.js";

const DIRECTIONAL_OR_WALK_SUFFIX = /_(WALK|UP|DOWN|LEFT|RIGHT)(_|$)/;
const SHEETS_PREFIX = "assets/sheets/";

function extractDirectorySegments(sheetPath) {
  if (!sheetPath) {
    return [];
  }
  const normalized = sheetPath.replace(/\\/g, "/");
  const withoutPrefix = normalized.startsWith(SHEETS_PREFIX)
      ? normalized.slice(SHEETS_PREFIX.length)
      : normalized;
  const parts = withoutPrefix.split("/").filter(Boolean);
  return parts.length > 1 ? parts.slice(0, -1) : [];
}

function matchesPrefix(segments, prefixSegments) {
  if (prefixSegments.length > segments.length) {
    return false;
  }
  for (let index = 0; index < prefixSegments.length; index++) {
    if (segments[index] !== prefixSegments[index]) {
      return false;
    }
  }
  return true;
}

export class SpriteGridPanel {
  constructor(spriteRegistry, editorState) {
    this.spriteRegistry = spriteRegistry;
    this.state = editorState;
    this.sheets = [];
    this.selectedSegments = [];
    this.selectedSheetName = "";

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

    const title = document.createElement("span");
    title.textContent = "SPRITE PALETTE";

    this.resetButton = document.createElement("button");
    this.resetButton.type = "button";
    this.resetButton.className = "sprite-palette-link-btn";
    this.resetButton.textContent = "Reset";
    this.resetButton.title = "Clear folder and sheet filters";
    this.resetButton.addEventListener("click", () => {
      this.selectedSegments = [];
      this.selectedSheetName = "";
      this.#rebuildFilterControls();
      this.resetButton.blur();
    });

    header.append(title, this.resetButton);

    this.directorySelectsContainer = document.createElement("div");
    this.directorySelectsContainer.className = "sprite-palette-section";

    this.sheetSelect = document.createElement("select");
    this.sheetSelect.className = "sprite-palette-select";
    this.sheetSelect.addEventListener("change", () => {
      this.selectedSheetName = this.sheetSelect.value;
      this.#syncResetVisibility();
      this.#renderGrid();
      this.sheetSelect.blur();
    });

    this.grid = document.createElement("div");
    this.grid.className = "sprite-palette-grid";

    this.root.append(header, this.directorySelectsContainer, this.sheetSelect, this.grid);
  }

  refresh() {
    this.sheets = this.spriteRegistry
        .getSheetsWithSprites()
        .map(({sheetName, sheetPath, sprites}) => ({
          sheetName,
          directorySegments: extractDirectorySegments(sheetPath),
          sprites: sprites.filter(({spriteId}) => !DIRECTIONAL_OR_WALK_SUFFIX.test(spriteId)),
        }))
        .filter((sheet) => sheet.sprites.length > 0);

    this.selectedSegments = [];
    this.selectedSheetName = "";
    this.#rebuildFilterControls();
  }

  #rebuildFilterControls() {
    this.#renderDirectorySelects();
    this.#renderSheetSelect();
    this.#syncResetVisibility();
    this.#renderGrid();
  }

  #syncResetVisibility() {
    this.resetButton.hidden = this.selectedSegments.length === 0 && this.selectedSheetName === "";
  }

  #collectChildFoldersAtDepth(prefixSegments) {
    const depth = prefixSegments.length;
    const folderNames = new Set();

    for (const sheet of this.sheets) {
      if (sheet.directorySegments.length > depth && matchesPrefix(sheet.directorySegments, prefixSegments)) {
        folderNames.add(sheet.directorySegments[depth]);
      }
    }

    return Array.from(folderNames).sort((first, second) => first.localeCompare(second));
  }

  #renderDirectorySelects() {
    this.directorySelectsContainer.innerHTML = "";

    for (let depth = 0; depth <= this.selectedSegments.length; depth++) {
      const prefixSegments = this.selectedSegments.slice(0, depth);
      const childFolders = this.#collectChildFoldersAtDepth(prefixSegments);

      if (childFolders.length === 0) {
        break;
      }

      const select = document.createElement("select");
      select.className = "sprite-palette-select";

      const allOption = document.createElement("option");
      allOption.value = "";
      allOption.textContent = depth === 0
          ? "All Folders"
          : `All in ${prefixSegments[depth - 1]}`;
      select.appendChild(allOption);

      for (const folderName of childFolders) {
        const option = document.createElement("option");
        option.value = folderName;
        option.textContent = folderName;
        select.appendChild(option);
      }

      select.value = this.selectedSegments[depth] ?? "";
      select.addEventListener("change", () => {
        const chosenFolder = select.value;
        this.selectedSegments = chosenFolder
            ? [...this.selectedSegments.slice(0, depth), chosenFolder]
            : this.selectedSegments.slice(0, depth);
        this.selectedSheetName = "";
        this.#rebuildFilterControls();
        select.blur();
      });

      this.directorySelectsContainer.appendChild(select);
    }
  }

  #getDirectoryFilteredSheets() {
    return this.sheets.filter((sheet) =>
        matchesPrefix(sheet.directorySegments, this.selectedSegments)
    );
  }

  #renderSheetSelect() {
    const matchingSheets = this.#getDirectoryFilteredSheets();
    const totalSpritesCount = matchingSheets.reduce((sum, sheet) => sum + sheet.sprites.length, 0);

    this.sheetSelect.innerHTML = "";

    const allOption = document.createElement("option");
    allOption.value = "";
    allOption.textContent = `All Sheets (${totalSpritesCount})`;
    this.sheetSelect.appendChild(allOption);

    for (const sheet of matchingSheets) {
      const option = document.createElement("option");
      option.value = sheet.sheetName;
      option.textContent = `${sheet.sheetName} (${sheet.sprites.length})`;
      this.sheetSelect.appendChild(option);
    }

    const stillExists = matchingSheets.some((sheet) => sheet.sheetName === this.selectedSheetName);
    if (!stillExists) {
      this.selectedSheetName = "";
    }
    this.sheetSelect.value = this.selectedSheetName;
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

    const matchingSheets = this.#getDirectoryFilteredSheets();
    const visibleSprites = this.selectedSheetName === ""
        ? matchingSheets.flatMap((sheet) => sheet.sprites)
        : (matchingSheets.find((sheet) => sheet.sheetName === this.selectedSheetName)?.sprites ?? []);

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
