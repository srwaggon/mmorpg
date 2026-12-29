import {TOOL_MODES} from "./tileBrush.js";
import {PaintTool} from "./tools/paintTool.js";
import {PropTool} from "./tools/propTool.js";
import {SpawnTool} from "./tools/spawnTool.js";
import {WarpTool} from "./tools/warpTool.js";

function isTypingInFormField(event) {
  const tagName = event.target?.tagName;
  return tagName === "INPUT" || tagName === "TEXTAREA" || tagName === "SELECT";
}

export class MapEditor {
  constructor(canvas, editorState, {
    isJoined,
    screenToWorld,
    onPlaceProp,
    onRemoveProp,
    onSetTileWarp,
    onSetTileSpawn,
    onSetTileProperties,
    worldState,
  }) {
    this.canvas = canvas;
    this.state = editorState;
    this.worldState = worldState;
    this.toolsByMode = {
      [TOOL_MODES.PAINT]: new PaintTool(editorState, {onSetTileProperties}),
      [TOOL_MODES.WARP]: new WarpTool(editorState, {onSetTileWarp}),
      [TOOL_MODES.SPAWN]: new SpawnTool(editorState, {onSetTileSpawn}),
      [TOOL_MODES.PROP]: new PropTool(editorState, {worldState, onPlaceProp, onRemoveProp}),
    };

    this.#bindKeyboardShortcuts(isJoined);
    this.#bindCanvasPointerEvents(canvas, isJoined, screenToWorld);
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

  get propSelection() {
    return this.state.propSelection;
  }

  get selectedSpawnTemplate() {
    const selectedId = this.state.spawnSelection.templateId;
    return this.state.actorTemplates.find((template) => template.id === selectedId) ?? null;
  }

  get selectedPropDefinition() {
    const selectedId = this.state.propSelection.definitionId;
    return this.state.propDefinitions.find((def) => def.id === selectedId) ?? null;
  }

  get #activeTool() {
    return this.toolsByMode[this.state.toolMode] ?? null;
  }

  #bindKeyboardShortcuts(isJoined) {
    window.addEventListener("keydown", (keyboardEvent) => {
      if (!isJoined() || isTypingInFormField(keyboardEvent)) {
        return;
      }

      if (keyboardEvent.code === "KeyE") {
        this.#activeTool?.onPointerUp?.();
        this.state.toggleEnabled();
        if (this.state.enabled) {
          this.state.seedDefaultWarpLocation(this.worldState.currentMap);
        }
      }
    });
  }

  #bindCanvasPointerEvents(canvas, isJoined, screenToWorld) {
    canvas.addEventListener("mousemove", (mouseEvent) => {
      if (!this.state.enabled || !isJoined()) {
        this.state.setHoveredTile(null);
        return;
      }
      const context = this.#buildPointerContext(mouseEvent, screenToWorld);
      if (!context) {
        return;
      }
      this.state.setHoveredTile(context.tileCoordinate);
      this.#activeTool?.onPointerMove?.(mouseEvent, context);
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

      const context = this.#buildPointerContext(mouseEvent, screenToWorld);
      if (!context) {
        return;
      }

      if (this.#isEyedropperClick(mouseEvent)) {
        mouseEvent.preventDefault();
        this.#activeTool?.onSample?.(mouseEvent, context);
        return;
      }

      if (mouseEvent.button !== 0 && mouseEvent.button !== 2) {
        return;
      }

      this.state.setHoveredTile(context.tileCoordinate);
      this.#activeTool?.onPointerDown?.(mouseEvent, context);
    });

    window.addEventListener("mouseup", () => {
      this.#activeTool?.onPointerUp?.();
    });

    canvas.addEventListener("mouseleave", () => {
      this.state.setHoveredTile(null);
    });
  }

  #isEyedropperClick(mouseEvent) {
    return mouseEvent.button === 1 || (mouseEvent.button === 0 && mouseEvent.altKey);
  }

  #buildPointerContext(mouseEvent, screenToWorld) {
    const currentMap = this.worldState.currentMap;
    if (!currentMap) {
      return null;
    }

    const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);
    const tileX = Math.floor(worldX / currentMap.tileSize);
    const tileY = Math.floor(worldY / currentMap.tileSize);
    const inBounds =
        tileY >= 0 &&
        tileY < currentMap.tiles.length &&
        tileX >= 0 &&
        tileX < currentMap.tiles[0].length;

    const tileCoordinate = inBounds
        ? {
          tileX,
          tileY,
          worldX: Math.round(worldX),
          worldY: Math.round(worldY),
          shiftKey: Boolean(mouseEvent.shiftKey),
        }
        : null;
    const sampledTile = tileCoordinate
        ? currentMap.tiles[tileCoordinate.tileY]?.[tileCoordinate.tileX] ?? null
        : null;

    return {
      currentMap,
      worldX,
      worldY,
      tileCoordinate,
      sampledTile,
    };
  }
}
