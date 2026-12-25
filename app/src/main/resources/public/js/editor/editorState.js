import {
  COLLISION_RULES,
  LAYER_TARGETS,
  TOOL_MODES,
  createDefaultTileBrush,
  createDefaultWarpDestination,
  sampleBrushFromTile,
} from "./tileBrush.js";

export class EditorState {
  constructor() {
    this.enabled = false;
    this.toolMode = TOOL_MODES.PAINT;
    this.brush = createDefaultTileBrush();
    this.warpDestination = createDefaultWarpDestination();
    this.hasCustomWarpDestination = false;
    this.selectedSavedBrushId = null;
    this.hoveredTile = null;
    this.listeners = new Set();
  }

  subscribe(listener) {
    this.listeners.add(listener);
    listener(this);
    return () => this.listeners.delete(listener);
  }

  #notify() {
    for (const listener of this.listeners) {
      listener(this);
    }
  }

  toggleEnabled() {
    this.enabled = !this.enabled;
    if (!this.enabled) {
      this.hoveredTile = null;
    }
    this.#notify();
  }

  seedDefaultWarpMap(mapId) {
    if (!mapId || this.hasCustomWarpDestination) {
      return;
    }
    if (this.warpDestination.targetMapId === mapId) {
      return;
    }
    this.warpDestination = {
      ...this.warpDestination,
      targetMapId: mapId,
    };
    this.#notify();
  }

  setToolMode(toolMode) {
    if (this.toolMode === toolMode) {
      return;
    }
    this.toolMode = toolMode;
    this.#notify();
  }

  setLayerTarget(layerTarget) {
    if (this.brush.layerTarget === layerTarget) {
      return;
    }
    this.brush = {...this.brush, layerTarget};
    this.selectedSavedBrushId = null;
      this.#notify();
    }

  selectSprite(spriteId) {
    const nextLayerTarget = this.brush.layerTarget === LAYER_TARGETS.NONE
        ? LAYER_TARGETS.GROUND
        : this.brush.layerTarget;

    this.toolMode = TOOL_MODES.PAINT;
    this.brush = {
      ...this.brush,
      layerTarget: nextLayerTarget,
      spriteId,
    };
    this.selectedSavedBrushId = null;
    this.#notify();
  }

  setWalkingRule(walkingRule) {
    if (this.brush.walkingRule === walkingRule) {
      return;
      }
    this.brush = {...this.brush, walkingRule};
    this.selectedSavedBrushId = null;
    this.#notify();
    }

  setFlyingRule(flyingRule) {
    if (this.brush.flyingRule === flyingRule) {
      return;
    }
    this.brush = {...this.brush, flyingRule};
    this.selectedSavedBrushId = null;
    this.#notify();
  }

  resetBrushRules() {
    this.brush = {
      ...this.brush,
      layerTarget: LAYER_TARGETS.GROUND,
      walkingRule: COLLISION_RULES.UNCHANGED,
      flyingRule: COLLISION_RULES.UNCHANGED,
    };
    this.selectedSavedBrushId = null;
    this.#notify();
  }

  applySavedBrush(savedBrush) {
    this.toolMode = TOOL_MODES.PAINT;
    this.selectedSavedBrushId = savedBrush.id ?? null;
    this.brush = {
      layerTarget: savedBrush.layerTarget ?? LAYER_TARGETS.GROUND,
      spriteId: savedBrush.spriteId ?? this.brush.spriteId,
      walkingRule: savedBrush.walkingRule ?? COLLISION_RULES.UNCHANGED,
      flyingRule: savedBrush.flyingRule ?? COLLISION_RULES.UNCHANGED,
    };
    this.#notify();
  }

  sampleTile(sampledTile, includeCollisionFlags) {
    this.brush = sampleBrushFromTile(sampledTile, this.brush, includeCollisionFlags);
    this.selectedSavedBrushId = null;
    this.#notify();
  }

  updateWarpDestination(partialDestination) {
    this.hasCustomWarpDestination = true;
    this.warpDestination = {
      ...this.warpDestination,
      ...partialDestination,
    };
    this.#notify();
    }

  sampleWarpFromTile(sampledTile, mapId, tileX, tileY) {
    this.hasCustomWarpDestination = true;
    if (sampledTile.warpTarget) {
      this.warpDestination = {
        targetMapId: sampledTile.warpTarget.targetMapId,
        targetTileX: Number(sampledTile.warpTarget.targetTileX),
        targetTileY: Number(sampledTile.warpTarget.targetTileY),
      };
    } else {
      this.warpDestination = {
        targetMapId: mapId,
        targetTileX: tileX,
        targetTileY: tileY,
      };
    }
    this.#notify();
  }


  setHoveredTile(hoveredTile) {
    this.hoveredTile = hoveredTile;
  }
}
