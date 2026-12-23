export class MapEditor {
  constructor(canvas, { isJoined, screenToWorld, getCurrentMap, onPaintTile }) {
    this.canvas = canvas;
    this.enabled = false;
    this.brushes = [
      { id: "dirt", label: "Dirt" },
      { id: "grass", label: "Grass" },
      { id: "stone", label: "Stone" },
      { id: "water", label: "Water" },
    ];
    this.selectedBrushIndex = 0;
    this.hoveredTile = null;
    this.isPainting = false;
    this.lastPaintedKey = null;

    window.addEventListener("keydown", (keyboardEvent) =>  {
      if (!isJoined()) return;

      if (keyboardEvent.code === "KeyE") {
        this.enabled = !this.enabled;
        this.isPainting = false;
        this.lastPaintedKey = null;
        return;
      }

      if (!this.enabled) return;

      if (keyboardEvent.code.startsWith("Digit")) {
        const index = Number(keyboardEvent.code.replace("Digit", "")) - 1;
        if (index >= 0 && index < this.brushes.length) {
          this.selectedBrushIndex = index;
        }
      }
    });

    canvas.addEventListener("mousemove", (mouseEvent) => {
      if (!this.enabled || !isJoined()) {
        this.hoveredTile = null;
        return;
      }
      this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onPaintTile);
    });

    canvas.addEventListener("mousedown", (mouseEvent) => {
      if (!this.enabled || !isJoined || mouseEvent.button !== 0) return;
      this.isPainting = true;
      this.lastPaintedKey = null;
      this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onPaintTile);
    });

    window.addEventListener("mouseup", () => {
      this.isPainting = false;
      this.lastPaintedKey = null;
    });
  }

  get activeBrush() {
    return this.brushes[this.selectedBrushIndex]
  }

  #updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onPaintTile) {
    const currentMap = getCurrentMap();
    if (!currentMap) return;

    const { worldX, worldY } = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);
    const tileX = Math.floor(worldX / currentMap.tileSize);
    const tileY = Math.floor(worldY / currentMap.tileSize);

    if (tileY < 0 || tileY >= currentMap.tiles.length || tileX < 0 || tileX >= currentMap.tiles[0].length) {
      this.hoveredTile = null;
      return;
    }

    this.hoveredTile = { tileX, tileY };

    if (this.isPainting) {
      const key = `${tileX},${tileY}:${this.activeBrush.id}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onPaintTile(tileX, tileY, this.activeBrush.id);
      }
    }
  }
}
