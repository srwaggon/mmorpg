export class MapEditor {
  constructor(canvas, {
    isJoined,
    screenToWorld,
    getCurrentMap,
    onSetTileWarp,
    onSetTileProperties,
    onSampleSprite,
    onSamplePreset
  }) {
    this.canvas = canvas;
    this.enabled = false;
    this.brushes = [
      {id: "sprite", label: "Sprite", mode: "sprite"},
      {id: "block", label: "Block", mode: "block"},
      {id: "nofly", label: "No-Fly", mode: "nofly"},
      {id: "warp", label: "Warp", mode: "warp"},
      {id: "preset", label: "Preset", mode: "preset"},
    ];
    this.selectedBrushIndex = 0;
    this.selectedSpriteId = "grass";
    this.activePreset = {
      name: "Custom",
      spriteId: "grass",
      blocksWalking: false,
      blocksFlying: false,
    };
    this.hoveredTile = null;
    this.isPainting = false;
    this.paintBlockingValue = true;
    this.lastPaintedKey = null;
    this.onToggleEnabled = null;
    this.onSampleSprite = onSampleSprite ?? null;
    this.onSamplePreset = onSamplePreset ?? null;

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
      this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onSetTileProperties);
    });

    canvas.addEventListener("auxclick", (mouseEvent) => {
      if (this.enabled && mouseEvent.button === 1) {
        mouseEvent.preventDefault();
      }
    });

    canvas.addEventListener("mousedown", (mouseEvent) => {
      if (!this.enabled || !isJoined()) {
        return;
      }

      const isEyedropperClick = mouseEvent.button === 1 || (mouseEvent.button === 0 && mouseEvent.altKey);
      if (isEyedropperClick) {
        mouseEvent.preventDefault();
        this.#sampleTileAtCursor(mouseEvent, screenToWorld, getCurrentMap);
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
        this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onSetTileProperties);
        return;
      }

      if (mouseEvent.button !== 0) {
        return;
      }
      this.isPainting = true;
      this.lastPaintedKey = null;
      this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onSetTileProperties);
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

  selectPreset(preset) {
    this.activePreset = {
      name: preset.name || preset.spriteId || "Preset",
      spriteId: preset.spriteId,
      blocksWalking: Boolean(preset.blocksWalking),
      blocksFlying: Boolean(preset.blocksFlying),
    };
    const presetBrushIndex = this.brushes.findIndex((brush) => brush.mode === "preset");
    if (presetBrushIndex !== -1) {
      this.selectedBrushIndex = presetBrushIndex;
    }
  }

  #sampleTileAtCursor(mouseEvent, screenToWorld, getCurrentMap, includeCollisionFlags) {
    const currentMap = getCurrentMap();
    if (!currentMap) {
      return;
    }

    const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);
    const tileX = Math.floor(worldX / currentMap.tileSize);
    const tileY = Math.floor(worldY / currentMap.tileSize);
    const sampledTile = currentMap.tiles[tileY]?.[tileX];
    if (!sampledTile?.spriteId) {
      return;
    }

    if (includeCollisionFlags) {
      const sampledPreset = {
        name: `${sampledTile.spriteId} (sampled)`,
        spriteId: sampledTile.spriteId,
        blocksWalking: Boolean(sampledTile.blocksWalking),
        blocksFlying: Boolean(sampledTile.blocksFlying),
      };
      this.selectPreset(sampledPreset);
      this.onSamplePreset?.(sampledPreset);
      return;
    }

    this.selectSprite(sampledTile.spriteId);
    this.onSampleSprite?.(sampledTile.spriteId, sampledTile);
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

  #updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onSetTileProperties) {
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

    if (!this.isPainting || !onSetTileProperties) {
      return;
    }

    const brush = this.activeBrush;
    if (brush.mode === "sprite") {
      const key = `${tileX},${tileY}:sprite:${this.selectedSpriteId}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {spriteId: this.selectedSpriteId});
      }
      return;
    }

    if (brush.mode === "block") {
      const key = `${tileX},${tileY}:block:${this.paintBlockingValue}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {blocksWalking: this.paintBlockingValue});
      }
      return;
    }

    if (brush.mode === "nofly") {
      const key = `${tileX},${tileY}:nofly:${this.paintBlockingValue}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {blocksFlying: this.paintBlockingValue});
      }
      return;
    }

    if (brush.mode === "preset") {
      const {spriteId, blocksWalking, blocksFlying} = this.activePreset;
      const key = `${tileX},${tileY}:preset:${spriteId}:${blocksWalking}:${blocksFlying}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {spriteId, blocksWalking, blocksFlying});
      }
    }
  }
}
