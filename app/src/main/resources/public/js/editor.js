export class MapEditor {
  constructor(canvas, {
    isJoined,
    screenToWorld,
    getCurrentMap,
    onPaintTile,
    onSetTileWarp,
    onSetTileProperties
  }) {
    this.canvas = canvas;
    this.enabled = false;
    this.brushes = [
      {id: "dirt", label: "Dirt", mode: "template"},
      {id: "grass", label: "Grass", mode: "template"},
      {id: "stone", label: "Stone", mode: "template"},
      {id: "water", label: "Water", mode: "template"},
      {id: "warp", label: "Warp", mode: "warp"},
      {id: "block", label: "Block", mode: "block"},
      {id: "nofly", label: "No-Fly", mode: "nofly"},
      {id: "sprite", label: "Sprite", mode: "sprite"},
    ];
    this.selectedSpriteId = "grass";
    this.onToggleEnabled = null;
    this.selectedBrushIndex = 0;
    this.hoveredTile = null;
    this.isPainting = false;
    this.paintBlockingValue = true
    this.lastPaintedKey = null;

    window.addEventListener("keydown", (keyboardEvent) => {
      if (!isJoined()) {
        return;
      }

      if (keyboardEvent.code === "KeyE") {
        this.enabled = !this.enabled;
        this.isPainting = false;
        this.lastPaintedKey = null;
        this.onToggleEnabled?.(this.enabled);
        return;
      }

      if (!this.enabled) {
        return;
      }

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
      this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onPaintTile,
          onSetTileProperties);
    });

    canvas.addEventListener("mousedown", (mouseEvent) => {
      if (!this.enabled || !isJoined()) {
        return;
      }

      const brush = this.activeBrush;
      if (brush.mode === "warp") {
        this.#handleWarpToolClick(mouseEvent, screenToWorld, getCurrentMap, onSetTileWarp);
        return;
      }

      if (brush.mode === "block" || brush.mode === "nofly") {
        if (mouseEvent.button !== 0 && mouseEvent.button !== 2) {
          return;
        }
        this.isPainting = true;
        this.paintBlockingValue = mouseEvent.button === 0;
        this.lastPaintedKey = null;
        this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onPaintTile,
            onSetTileProperties);
        return;
      }

      if (mouseEvent.button !== 0) {
        return;
      }
      this.isPainting = true;
      this.lastPaintedKey = null;
      this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onPaintTile,
          onSetTileProperties);
    });

    window.addEventListener("mouseup", () => {
      this.isPainting = false;
      this.lastPaintedKey = null;
    });

    canvas.addEventListener("mouseleave", () => {
      this.hoveredTile = null;
    });
  }

  get activeBrush() {
    return this.brushes[this.selectedBrushIndex];
  }

  selectSprite(spriteId) {
    this.selectedSpriteId = spriteId;
    const spriteBrushIndex = this.brushes.findIndex((brush) => brush.mode === "sprite");
    if (spriteBrushIndex !== -1) {
      this.selectedBrushIndex = spriteBrushIndex;
    }
  }

  #handleWarpToolClick(mouseEvent, screenToWorld, getCurrentMap, onSetTileWarp) {
    const currentMap = getCurrentMap();
    if (!currentMap || !onSetTileWarp) {
      return;
    }

    const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);
    const tileX = Math.floor(worldX / currentMap.tileSize);
    const tileY = Math.floor(worldY / currentMap.tileSize);
    if (tileY < 0 || tileY >= currentMap.tiles.length || tileX < 0 || tileX
        >= currentMap.tiles[0].length) {
      return;
    }

    if (mouseEvent.button === 2) {
      onSetTileWarp(tileX, tileY, null, 0, 0);
      return;
    }
    if (mouseEvent.button !== 0) {
      return;
    }

    const existingWarp = currentMap.tiles[tileY][tileX]?.warpTarget;
    const defaultInput = existingWarp
        ? `${existingWarp.targetMapId} ${existingWarp.targetTileX} ${existingWarp.targetTileY}`
        : `${currentMap.mapId} 5 5`;

    const rawInput = window.prompt(
        `Set warp at (${tileX}, ${tileY}) — format: <targetMapId> <targetTileX> <targetTileY> (leave blank to clear):`,
        defaultInput
    );
    if (rawInput === null) {
      return;
    }

    const trimmed = rawInput.trim();
    if (!trimmed) {
      onSetTileWarp(tileX, tileY, null, 0, 0);
      return;
    }

    const parts = trimmed.split(/\s+/);
    if (parts.length !== 3 || Number.isNaN(Number(parts[1])) || Number.isNaN(Number(parts[2]))) {
      window.alert("Invalid format. Expected: <targetMapId> <targetTileX> <targetTileY>");
      return;
    }

    onSetTileWarp(tileX, tileY, parts[0], Number(parts[1]), Number(parts[2]));
  }

  #updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onPaintTile, onSetTileProperties) {
    const currentMap = getCurrentMap();
    if (!currentMap) {
      return;
    }

    const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);
    const tileX = Math.floor(worldX / currentMap.tileSize);
    const tileY = Math.floor(worldY / currentMap.tileSize);

    if (tileY < 0 || tileY >= currentMap.tiles.length || tileX < 0 || tileX
        >= currentMap.tiles[0].length) {
      this.hoveredTile = null;
      return;
    }

    this.hoveredTile = {
      tileX,
      tileY,
      worldX: Math.round(worldX),
      worldY: Math.round(worldY),
    };

    if (!this.isPainting) {
      return;
    }

    const brush = this.activeBrush;
    if (brush.mode === "block" && onSetTileProperties) {
      const key = `${tileX},${tileY}:block:${this.paintBlockingValue}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {blocksWalking: this.paintBlockingValue});
      }
      return;
    }

    if (brush.mode === "nofly" && onSetTileProperties) {
      const key = `${tileX},${tileY}:nofly:${this.paintBlockingValue}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {blocksFlying: this.paintBlockingValue});
      }
      return;
    }

    if (brush.mode === "sprite" && onSetTileProperties) {
      const key = `${tileX},${tileY}:sprite:${this.selectedSpriteId}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {spriteId: this.selectedSpriteId});
      }
      return;
    }

    if (brush.mode === "template" && onPaintTile) {
      const key = `${tileX},${tileY}:template:${brush.id}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onPaintTile(tileX, tileY, brush.id);
      }
    }
  }
}
