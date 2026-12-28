import {
  COLLISION_RULES,
  createDefaultTileBrush,
  createDefaultWarpDestination,
  LAYER_TARGETS,
  sampleBrushFromTile,
  TOOL_MODES,
  WARP_ADDRESS_MODES,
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
    this.actorTemplates = [];
    this.spawnSelection = {
      templateId: "",
      nameOverride: "",
    };
    this.propDefinitions = [];
    this.propSelection = {
      definitionId: "",
      customText: "",
      snapToGrid: true,
    };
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

  seedDefaultWarpLocation(currentMap) {
    if (!currentMap || this.hasCustomWarpDestination) {
      return;
    }
    if (currentMap.worldCoordinate) {
      this.warpDestination = {
        ...this.warpDestination,
        addressMode: WARP_ADDRESS_MODES.WORLD,
        worldId: currentMap.worldCoordinate.worldId,
        worldX: currentMap.worldCoordinate.x,
        worldY: currentMap.worldCoordinate.y,
        targetMapId: currentMap.mapId ?? "",
      };
    } else if (currentMap.mapId) {
      this.warpDestination = {
        ...this.warpDestination,
        addressMode: WARP_ADDRESS_MODES.MAP_ID,
        targetMapId: currentMap.mapId,
      };
    }
    this.#notify();
  }

  setToolMode(toolMode) {
    if (this.toolMode === toolMode) {
      return;
    }
    this.toolMode = toolMode;
    this.#notify();
  }

  setWarpAddressMode(addressMode) {
    if (this.warpDestination.addressMode === addressMode) {
      return;
    }
    this.hasCustomWarpDestination = true;
    this.warpDestination = {
      ...this.warpDestination,
      addressMode,
    };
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

  sampleWarpFromTile(sampledTile, currentMap, tileX, tileY) {
    this.hasCustomWarpDestination = true;
    const existingWarp = sampledTile.warpTarget;

    if (existingWarp?.worldCoordinate) {
      this.warpDestination = {
        ...this.warpDestination,
        addressMode: WARP_ADDRESS_MODES.WORLD,
        worldId: existingWarp.worldCoordinate.worldId,
        worldX: Number(existingWarp.worldCoordinate.x),
        worldY: Number(existingWarp.worldCoordinate.y),
        targetTileX: Number(existingWarp.targetTileX),
        targetTileY: Number(existingWarp.targetTileY),
      };
    } else if (existingWarp?.targetMapId) {
      this.warpDestination = {
        ...this.warpDestination,
        addressMode: WARP_ADDRESS_MODES.MAP_ID,
        targetMapId: existingWarp.targetMapId,
        targetTileX: Number(existingWarp.targetTileX),
        targetTileY: Number(existingWarp.targetTileY),
      };
    } else if (currentMap?.worldCoordinate) {
      this.warpDestination = {
        ...this.warpDestination,
        addressMode: WARP_ADDRESS_MODES.WORLD,
        worldId: currentMap.worldCoordinate.worldId,
        worldX: currentMap.worldCoordinate.x,
        worldY: currentMap.worldCoordinate.y,
        targetTileX: tileX,
        targetTileY: tileY,
      };
    } else {
      this.warpDestination = {
        ...this.warpDestination,
        addressMode: WARP_ADDRESS_MODES.MAP_ID,
        targetMapId: currentMap?.mapId ?? "",
        targetTileX: tileX,
        targetTileY: tileY,
      };
    }

    this.#notify();
  }

  setHoveredTile(hoveredTile) {
    this.hoveredTile = hoveredTile;
  }

  setActorTemplates(templates) {
    this.actorTemplates = Array.isArray(templates) ? templates : [];
    if (!this.spawnSelection.templateId && this.actorTemplates.length > 0) {
      this.spawnSelection = {
        ...this.spawnSelection,
        templateId: this.actorTemplates[0].id,
      };
    }
    this.#notify();
  }

  selectSpawnTemplate(templateId) {
    this.spawnSelection = {
      ...this.spawnSelection,
      templateId,
    };
    this.#notify();
  }

  setSpawnNameOverride(nameOverride) {
    this.spawnSelection = {
      ...this.spawnSelection,
      nameOverride,
    };
    this.#notify();
  }

  sampleSpawnFromTile(existingSpawn) {
    if (!existingSpawn) {
      return;
    }
    this.spawnSelection = {
      templateId: existingSpawn.templateId ?? this.spawnSelection.templateId,
      nameOverride: existingSpawn.nameOverride ?? "",
    };
    this.#notify();
  }

  setPropDefinitions(definitions) {
    this.propDefinitions = Array.isArray(definitions) ? definitions : [];
    if (!this.propSelection.definitionId && this.propDefinitions.length > 0) {
      this.propSelection = {
        ...this.propSelection,
        definitionId: this.propDefinitions[0].id,
      };
    }
    this.#notify();
  }

  selectPropDefinition(definitionId) {
    this.propSelection = {
      ...this.propSelection,
      definitionId,
    };
    this.#notify();
  }

  setPropCustomText(customText) {
    this.propSelection = {
      ...this.propSelection,
      customText,
    };
    this.#notify();
  }

  setPropSnapToGrid(snapToGrid) {
    this.propSelection = {
      ...this.propSelection,
      snapToGrid: Boolean(snapToGrid),
    };
    this.#notify();
  }

  samplePropFromWorld(existingProp) {
    if (!existingProp) {
      return;
    }
    this.propSelection = {
      ...this.propSelection,
      definitionId: existingProp.definitionId ?? this.propSelection.definitionId,
    };
    this.#notify();
  }

}
