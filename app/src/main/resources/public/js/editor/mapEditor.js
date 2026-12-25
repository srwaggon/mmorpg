export class MapEditor {
  constructor(canvas, editorState, {
    isJoined,
    screenToWorld,
    getCurrentMap,
    onSetTileWarp,
    onSetTileProperties
  }) {
    this.canvas = canvas;
    this.state = editorState;
    this.isPainting = false;
    this.paintBlockingValue = true;
    this.lastPaintedKey = null;

    window.addEventListener("keydown", (keyboardEvent) => {
      if (!isJoined()) {
        return;
      }

      if (keyboardEvent.code === "KeyE") {
        this.isPainting = false;
        this.lastPaintedKey = null;
        this.state.toggleEnabled();
        return;
      }

      if (!this.state.enabled) {
        return;
      }

      if (keyboardEvent.code.startsWith("Digit")) {
        const index = Number(keyboardEvent.code.replace("Digit", "")) - 1;
        this.state.selectBrushIndex(index);
      }
    });

    canvas.addEventListener("mousemove", (mouseEvent) => {
      if (!this.state.enabled || !isJoined()) {
        this.state.setHoveredTile(null);
        return;
      }
      this.#updateHoverAndPaint(mouseEvent, screenToWorld, getCurrentMap, onSetTileProperties);
    });

    canvas.addEventListener("auxclick", (mouseEvent) => {
      if (this.state.enabled && mouseEvent.button === 1) {
        mouseEvent.preventDefault();
      }
    });

    canvas.addEventListener("mousedown", (mouseEvent) => {
      if (!this.state.enabled || !isJoined()) {
        return;
      }

      const isEyedropperClick = mouseEvent.button === 1 || (mouseEvent.button === 0
          && mouseEvent.altKey);
      if (isEyedropperClick) {
        mouseEvent.preventDefault();
        this.#sampleTileAtCursor(mouseEvent, screenToWorld, getCurrentMap, mouseEvent.shiftKey);
        return;
      }

      const brush = this.state.activeBrush;
      if (brush.mode === "warp") {
        this.#handleWarpToolClick(mouseEvent, screenToWorld, getCurrentMap, onSetTileWarp);
        return;
      }

      if (brush.mode === "foreground" || brush.mode === "block" || brush.mode === "nofly") {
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
      this.state.setHoveredTile(null);
    });
  }

  get enabled() {
    return this.state.enabled;
  }

  get brushes() {
    return this.state.brushes;
  }

  get selectedBrushIndex() {
    return this.state.selectedBrushIndex;
  }

  get activeBrush() {
    return this.state.activeBrush;
  }

  get selectedSpriteId() {
    return this.state.selectedSpriteId;
  }

  get activePreset() {
    return this.state.activePreset;
  }

  get hoveredTile() {
    return this.state.hoveredTile;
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
    if (!sampledTile) {
      return;
    }

    if (includeCollisionFlags) {
      const labelBase = sampledTile.foregroundSpriteId || sampledTile.spriteId || "tile";
      this.state.selectPreset({
        name: `${labelBase} (sampled)`,
        spriteId: sampledTile.spriteId ?? null,
        foregroundSpriteId: sampledTile.foregroundSpriteId ?? null,
        blocksWalking: Boolean(sampledTile.blocksWalking),
        blocksFlying: Boolean(sampledTile.blocksFlying),
      });
      return;
    }

    if (this.state.activeBrush.mode === "foreground" && sampledTile.foregroundSpriteId) {
      this.state.selectForegroundSprite(sampledTile.foregroundSpriteId);
      return;
    }

    if (sampledTile.spriteId) {
      this.state.selectSprite(sampledTile.spriteId);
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
      this.state.setHoveredTile(null);
      return;
    }

    this.state.setHoveredTile({
      tileX,
      tileY,
      worldX: Math.round(worldX),
      worldY: Math.round(worldY),
    });

    if (!this.isPainting || !onSetTileProperties) {
      return;
    }

    const brush = this.state.activeBrush;
    if (brush.mode === "sprite") {
      const spriteId = this.state.selectedSpriteId;
      const key = `${tileX},${tileY}:sprite:${spriteId}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {spriteId});
      }
      return;
    }

    if (brush.mode === "foreground") {
      const foregroundSpriteId = this.paintBlockingValue ? this.state.selectedSpriteId : "";
      const key = `${tileX},${tileY}:foreground:${foregroundSpriteId}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY, {foregroundSpriteId});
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
      const {spriteId, foregroundSpriteId, blocksWalking, blocksFlying} = this.state.activePreset;
      const key = `${tileX},${tileY}:preset:${spriteId}:${foregroundSpriteId}:${blocksWalking}:${blocksFlying}`;
      if (key !== this.lastPaintedKey) {
        this.lastPaintedKey = key;
        onSetTileProperties(tileX, tileY,
            {spriteId, foregroundSpriteId, blocksWalking, blocksFlying});
      }
    }
  }
}
