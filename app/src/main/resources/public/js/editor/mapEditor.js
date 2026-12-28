import {
  TOOL_MODES,
  WARP_ADDRESS_MODES,
  buildTilePropertyPayload,
  hasPaintableEffect,
} from "./tileBrush.js";

function isTypingInFormField(event) {
  const tagName = event.target?.tagName;
  return tagName === "INPUT" || tagName === "TEXTAREA" || tagName === "SELECT";
}

export class MapEditor {
  constructor(canvas, editorState, {
    isJoined,
    screenToWorld,
    getCurrentMap,
    getProps,
    onPlaceProp,
    onRemoveProp,
    onSetTileWarp,
    onSetTileSpawn,
    onSetTileProperties,
  }) {
    this.canvas = canvas;
    this.state = editorState;
    this.getProps = getProps;
    this.onPlaceProp = onPlaceProp;
    this.onRemoveProp = onRemoveProp;
    this.isPainting = false;
    this.isEraseStroke = false;
    this.lastPaintedKey = null;

    this.#bindKeyboardShortcuts(isJoined, getCurrentMap);
    this.#bindCanvasPointerEvents(
        canvas,
        isJoined,
        screenToWorld,
        getCurrentMap,
        onSetTileWarp,
        onSetTileProperties,
        onSetTileSpawn
    );
  }

  get enabled() {
    return this.state.enabled;
  }

  get hoveredTile() {
    return this.state.hoveredTile;
  }

  get toolMode() {
    return this.state.toolMode;
  }

  get warpDestination() {
    return this.state.warpDestination;
  }

  get selectedSpawnTemplate() {
    const selectedId = this.state.spawnSelection.templateId;
    return this.state.actorTemplates.find((template) => template.id === selectedId) ?? null;
  }

  #bindKeyboardShortcuts(isJoined, getCurrentMap) {
    window.addEventListener("keydown", (keyboardEvent) => {
      if (!isJoined() || isTypingInFormField(keyboardEvent)) {
        return;
      }

      if (keyboardEvent.code === "KeyE") {
        this.#resetStroke();
        this.state.toggleEnabled();
        if (this.state.enabled) {
          this.state.seedDefaultWarpLocation(getCurrentMap());
        }
      }
    });
  }

  #bindCanvasPointerEvents(
      canvas,
      isJoined,
      screenToWorld,
      getCurrentMap,
      onSetTileWarp,
      onSetTileProperties,
      onSetTileSpawn
  ) {
    canvas.addEventListener("mousemove", (mouseEvent) => {
      if (!this.state.enabled || !isJoined()) {
        this.state.setHoveredTile(null);
        return;
      }
      this.#updateHoverAndApply(mouseEvent, screenToWorld, getCurrentMap, onSetTileProperties);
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

      if (this.#isEyedropperClick(mouseEvent)) {
        mouseEvent.preventDefault();
        this.#sampleAtCursor(mouseEvent, screenToWorld, getCurrentMap);
        return;
      }

      if (mouseEvent.button !== 0 && mouseEvent.button !== 2) {
        return;
      }

      if (this.state.toolMode === TOOL_MODES.WARP) {
        this.#applyWarpClick(mouseEvent, screenToWorld, getCurrentMap, onSetTileWarp);
        return;
      }

      if (this.state.toolMode === TOOL_MODES.SPAWN) {
        this.#applySpawnClick(mouseEvent, screenToWorld, getCurrentMap, onSetTileSpawn);
        return;
      }

      if (this.state.toolMode === TOOL_MODES.PROP) {
        this.#applyPropClick(mouseEvent, screenToWorld, getCurrentMap)
        return;
      }

      this.isPainting = true;
      this.isEraseStroke = mouseEvent.button === 2;
      this.lastPaintedKey = null;
      this.#updateHoverAndApply(mouseEvent, screenToWorld, getCurrentMap, onSetTileProperties);
    });

    window.addEventListener("mouseup", () => {
      this.#resetStroke();
    });

    canvas.addEventListener("mouseleave", () => {
      this.state.setHoveredTile(null);
    });
  }

  #resetStroke() {
    this.isPainting = false;
    this.isEraseStroke = false;
    this.lastPaintedKey = null;
  }

  #isEyedropperClick(mouseEvent) {
    return mouseEvent.button === 1 || (mouseEvent.button === 0 && mouseEvent.altKey);
  }

  #resolveTileCoordinate(mouseEvent, screenToWorld, currentMap) {
    const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);
    const tileX = Math.floor(worldX / currentMap.tileSize);
    const tileY = Math.floor(worldY / currentMap.tileSize);

    if (
        tileY < 0 ||
        tileY >= currentMap.tiles.length ||
        tileX < 0 ||
        tileX >= currentMap.tiles[0].length
    ) {
      return null;
    }

    return {
      tileX,
      tileY,
      worldX: Math.round(worldX),
      worldY: Math.round(worldY),
    };
  }

  #sampleAtCursor(mouseEvent, screenToWorld, getCurrentMap) {
    const currentMap = getCurrentMap();
    if (!currentMap) {
      return;
    }

    const coordinate = this.#resolveTileCoordinate(mouseEvent, screenToWorld, currentMap);
    if (!coordinate) {
      return;
    }

    const sampledTile = currentMap.tiles[coordinate.tileY]?.[coordinate.tileX];
    if (!sampledTile) {
      return;
    }

    if (this.state.toolMode === TOOL_MODES.WARP) {
      this.state.sampleWarpFromTile(sampledTile, currentMap, coordinate.tileX, coordinate.tileY);
      return;
    }

    if (this.state.toolMode === TOOL_MODES.SPAWN) {
      const existingSpawn = (currentMap.spawns ?? []).find(
          (spawn) => spawn.tileX === coordinate.tileX && spawn.tileY === coordinate.tileY
      );
      this.state.sampleSpawnFromTile(existingSpawn);
      return;
    }

    if (this.state.toolMode === TOOL_MODES.PROP) {
      const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);
      this.state.samplePropFromWorld(this.#findPropAt(worldX, worldY));
      return;
    }

    this.state.sampleTile(sampledTile, !mouseEvent.shiftKey);
  }

  #applyWarpClick(mouseEvent, screenToWorld, getCurrentMap, onSetTileWarp) {
    const currentMap = getCurrentMap();
    if (!currentMap || !onSetTileWarp) {
      return;
    }

    const coordinate = this.#resolveTileCoordinate(mouseEvent, screenToWorld, currentMap);
    if (!coordinate) {
      return;
    }

    if (mouseEvent.button === 2) {
      onSetTileWarp(coordinate.tileX, coordinate.tileY, null);
      return;
    }

    const {
      addressMode,
      worldId,
      worldX,
      worldY,
      targetMapId,
      targetTileX,
      targetTileY,
    } = this.state.warpDestination;

    if (!Number.isFinite(targetTileX) || !Number.isFinite(targetTileY)) {
      return;
    }

    if (addressMode === WARP_ADDRESS_MODES.MAP_ID) {
      const trimmedMapId = (targetMapId || "").trim();
      if (!trimmedMapId) {
        return;
      }
      onSetTileWarp(coordinate.tileX, coordinate.tileY, {
        targetMapId: trimmedMapId,
        worldCoordinate: null,
        targetTileX: Math.trunc(targetTileX),
        targetTileY: Math.trunc(targetTileY),
      });
      return;
    }

    const trimmedWorldId = (worldId || "").trim();
    if (!trimmedWorldId || !Number.isFinite(worldX) || !Number.isFinite(worldY)) {
      return;
    }

    onSetTileWarp(coordinate.tileX, coordinate.tileY, {
      targetMapId: null,
      worldCoordinate: {
        worldId: trimmedWorldId,
        x: Math.trunc(worldX),
        y: Math.trunc(worldY),
      },
      targetTileX: Math.trunc(targetTileX),
      targetTileY: Math.trunc(targetTileY),
    });
  }

  #applySpawnClick(mouseEvent, screenToWorld, getCurrentMap, onSetTileSpawn) {
    const currentMap = getCurrentMap();
    if (!currentMap || !onSetTileSpawn) {
      return;
    }

    const coordinate = this.#resolveTileCoordinate(mouseEvent, screenToWorld, currentMap);
    if (!coordinate) {
      return;
    }

    if (mouseEvent.button === 2) {
      onSetTileSpawn(coordinate.tileX, coordinate.tileY, null);
      return;
    }

    const {templateId, nameOverride} = this.state.spawnSelection;
    const trimmedTemplateId = (templateId || "").trim();
    if (!trimmedTemplateId) {
      return;
    }

    const trimmedName = (nameOverride || "").trim();
    onSetTileSpawn(coordinate.tileX, coordinate.tileY, {
      templateId: trimmedTemplateId,
      nameOverride: trimmedName || null,
    });
  }

  #applyPropClick(mouseEvent, screenToWorld, getCurrentMap) {
    const currentMap = getCurrentMap();
    if (!currentMap) {
      return;
    }

    const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);

    if (mouseEvent.button === 2) {
      const clickedProp = this.#findPropAt(worldX, worldY);
      if (clickedProp && this.onRemoveProp) {
        this.onRemoveProp(clickedProp.id);
      }
      return;
    }

    const {definitionId, customText, snapToGrid} = this.state.propSelection;
    const trimmedDefinitionId = (definitionId || "").trim();
    if (!trimmedDefinitionId || !this.onPlaceProp) {
      return;
    }

    const shouldSnap = Boolean(snapToGrid) && !mouseEvent.shiftKey;
    const tileSize = currentMap.tileSize || 16;
    const placeX = shouldSnap
        ? Math.floor(worldX / tileSize) * tileSize + tileSize / 2
        : Math.round(worldX);
    const placeY = shouldSnap
        ? (Math.floor(worldY / tileSize) + 1) * tileSize
        : Math.round(worldY);

    const trimmedCustomText = (customText || "").trim();
    this.onPlaceProp(trimmedDefinitionId, placeX, placeY, trimmedCustomText || null);
  }

  #findPropAt(worldX, worldY) {
    const props = this.getProps ? this.getProps() : [];
    if (!Array.isArray(props)) {
      return null;
    }

    const sortedByDepth = [...props].sort((first, second) => first.y - second.y);
    for (let index = sortedByDepth.length - 1; index >= 0; index -= 1) {
      const prop = sortedByDepth[index];
      if (!prop) {
        continue;
      }

      const width = prop.renderWidth || 16;
      const height = prop.renderHeight || 16;
      const drawX = prop.x - width / 2;
      const drawY = prop.spriteAnchor === "BOTTOM_CENTER"
          ? prop.y - height
          : prop.spriteAnchor === "TOP_LEFT"
              ? prop.y
              : prop.y - height / 2;

      if (
          worldX >= drawX &&
          worldX <= drawX + width &&
          worldY >= drawY &&
          worldY <= drawY + height
      ) {
        return prop;
      }
    }

    return null;
  }



  #updateHoverAndApply(mouseEvent, screenToWorld, getCurrentMap, onSetTileProperties) {
    const currentMap = getCurrentMap();
    if (!currentMap) {
      return;
    }

    const coordinate = this.#resolveTileCoordinate(mouseEvent, screenToWorld, currentMap);
    this.state.setHoveredTile(coordinate);

    if (!coordinate || !this.isPainting || !onSetTileProperties) {
      return;
    }

    if (this.state.toolMode !== TOOL_MODES.PAINT) {
      return;
    }

    const payload = buildTilePropertyPayload(this.state.brush, {
      isEraseStroke: this.isEraseStroke,
    });
    if (!hasPaintableEffect(payload)) {
      return;
    }

    const strokeKey = `${coordinate.tileX},${coordinate.tileY}:${JSON.stringify(payload)}`;
    if (strokeKey !== this.lastPaintedKey) {
      this.lastPaintedKey = strokeKey;
      onSetTileProperties(coordinate.tileX, coordinate.tileY, payload);
    }
  }
}
