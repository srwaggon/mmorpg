const PALETTE_STYLES = `
  .sprite-palette-drawer {
    position: fixed;
    top: 12px;
    right: 12px;
    width: 248px;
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
    padding-bottom: 6px;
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
`;

export class SpritePaletteDrawer {
  constructor(spriteRegistry, { onSelectSprite }) {
    this.spriteRegistry = spriteRegistry;
    this.onSelectSprite = onSelectSprite;
    this.sheets = [];
    this.selectedSheetIndex = 0;
    this.selectedSpriteId = null;

    this.#injectStyles();
    this.#buildDom();
    this.refresh();
  }

  #injectStyles() {
    if (document.getElementById("sprite-palette-styles")) return;
    const styleTag = document.createElement("style");
    styleTag.id = "sprite-palette-styles";
    styleTag.textContent = PALETTE_STYLES;
    document.head.appendChild(styleTag);
  }

  #buildDom() {
    this.container = document.createElement("aside");
    this.container.className = "sprite-palette-drawer";

    const header = document.createElement("div");
    header.className = "sprite-palette-header";
    header.textContent = "SPRITE PALETTE";

    this.sheetSelect = document.createElement("select");
    this.sheetSelect.className = "sprite-palette-select";
    this.sheetSelect.addEventListener("change", () => {
      this.selectedSheetIndex = Number(this.sheetSelect.value);
      this.#renderGrid();
      this.sheetSelect.blur(); // Return keyboard focus to game canvas
    });

    this.grid = document.createElement("div");
    this.grid.className = "sprite-palette-grid";

    this.container.append(header, this.sheetSelect, this.grid);
    document.body.appendChild(this.container);
  }

  refresh() {
    const allSheets = this.spriteRegistry.getSheetsWithSprites();
    // Filter out directional/walk animation sub-frames so tile & base sprites stay clean
    this.sheets = allSheets
        .map(({ sheetName, sprites }) => ({
          sheetName,
          sprites: sprites.filter(({ spriteId }) =>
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

    this.selectedSheetIndex = -1; // Default to showing all available sprites at once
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

    for (const { spriteId } of visibleSprites) {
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
        this.setSelectedSprite(spriteId);
        this.onSelectSprite(spriteId);
        button.blur(); // Keep WASD / E / Digit hotkeys active on window
      });

      this.grid.appendChild(button);
    }
  }
}
