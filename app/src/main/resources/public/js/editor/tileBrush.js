export const TOOL_MODES = {
  PAINT: "PAINT",
  WARP: "WARP",
  SPAWN: "SPAWN",
  PROP: "PROP",
};

export const WARP_ADDRESS_MODES = Object.freeze({
  WORLD: "WORLD",
  MAP_ID: "MAP_ID",
});

export const LAYER_TARGETS = Object.freeze({
  GROUND: "GROUND",
  OVERHEAD: "OVERHEAD",
  NONE: "NONE",
});

export const COLLISION_RULES = Object.freeze({
  UNCHANGED: "UNCHANGED",
  BLOCK: "BLOCK",
  ALLOW: "ALLOW",
});

export function createDefaultTileBrush() {
  return {
    layerTarget: LAYER_TARGETS.GROUND,
    spriteId: "grass",
    walkingRule: COLLISION_RULES.UNCHANGED,
    flyingRule: COLLISION_RULES.UNCHANGED,
  };
}

export function createDefaultWarpDestination(worldCoordinate = null) {
  return {
    addressMode: WARP_ADDRESS_MODES.WORLD,
    worldId: worldCoordinate?.worldId ?? "overworld",
    worldX: Number.isFinite(worldCoordinate?.x) ? worldCoordinate.x : 0,
    worldY: Number.isFinite(worldCoordinate?.y) ? worldCoordinate.y : 0,
    targetMapId: "",
    targetTileX: 5,
    targetTileY: 5,
  };
}

export function formatWarpTargetLabel(warpTarget) {
  if (!warpTarget) {
    return "";
  }
  const {worldCoordinate, targetMapId, targetTileX, targetTileY} = warpTarget;
  if (worldCoordinate?.worldId) {
    return `${worldCoordinate.worldId} (${worldCoordinate.x}, ${worldCoordinate.y}) @ tile (${targetTileX}, ${targetTileY})`;
  }
  return `${targetMapId} (${targetTileX}, ${targetTileY})`;
}

function resolveCollisionFlag(rule, isEraseStroke) {
  if (rule === COLLISION_RULES.UNCHANGED) {
    return null;
  }
  if (isEraseStroke) {
    return false;
  }
  return rule === COLLISION_RULES.BLOCK;
}

export function buildTilePropertyPayload(brush, {isEraseStroke = false} = {}) {
  const payload = {};

  if (brush.layerTarget === LAYER_TARGETS.GROUND) {
    payload.spriteId = isEraseStroke ? "" : brush.spriteId;
  } else if (brush.layerTarget === LAYER_TARGETS.OVERHEAD) {
    payload.foregroundSpriteId = isEraseStroke ? "" : brush.spriteId;
  }

  const blocksWalking = resolveCollisionFlag(brush.walkingRule, isEraseStroke);
  if (blocksWalking !== null) {
    payload.blocksWalking = blocksWalking;
  }

  const blocksFlying = resolveCollisionFlag(brush.flyingRule, isEraseStroke);
  if (blocksFlying !== null) {
    payload.blocksFlying = blocksFlying;
  }

  return payload;
}

export function hasPaintableEffect(payload) {
  return Object.keys(payload).length > 0;
}

export function sampleBrushFromTile(sampledTile, currentBrush, includeCollisionFlags) {
  const preferOverhead =
      currentBrush.layerTarget === LAYER_TARGETS.OVERHEAD && Boolean(
          sampledTile.foregroundSpriteId);

  const nextLayerTarget = preferOverhead
      ? LAYER_TARGETS.OVERHEAD
      : sampledTile.spriteId
          ? LAYER_TARGETS.GROUND
          : sampledTile.foregroundSpriteId
              ? LAYER_TARGETS.OVERHEAD
              : LAYER_TARGETS.NONE;

  const nextSpriteId = nextLayerTarget === LAYER_TARGETS.OVERHEAD
      ? sampledTile.foregroundSpriteId
      : nextLayerTarget === LAYER_TARGETS.GROUND
          ? sampledTile.spriteId
          : currentBrush.spriteId;

  if (!includeCollisionFlags) {
    return {
      ...currentBrush,
      layerTarget: nextLayerTarget,
      spriteId: nextSpriteId || currentBrush.spriteId,
    };
  }

  return {
    layerTarget: nextLayerTarget,
    spriteId: nextSpriteId || currentBrush.spriteId,
    walkingRule: sampledTile.blocksWalking ? COLLISION_RULES.BLOCK : COLLISION_RULES.ALLOW,
    flyingRule: sampledTile.blocksFlying ? COLLISION_RULES.BLOCK : COLLISION_RULES.ALLOW,
  };
}

export function normalizeSavedBrush(rawPreset) {
  if (rawPreset.layerTarget) {
    return {
      id: rawPreset.id || `brush-${Date.now()}`,
      name: rawPreset.name || rawPreset.spriteId || "Brush",
      layerTarget: rawPreset.layerTarget,
      spriteId: rawPreset.spriteId || "grass",
      walkingRule: rawPreset.walkingRule || COLLISION_RULES.UNCHANGED,
      flyingRule: rawPreset.flyingRule || COLLISION_RULES.UNCHANGED,
    };
  }

  const isOverhead = Boolean(rawPreset.foregroundSpriteId && !rawPreset.spriteId);
  const spriteId = rawPreset.foregroundSpriteId || rawPreset.spriteId || "grass";
  const layerTarget = isOverhead
      ? LAYER_TARGETS.OVERHEAD
      : rawPreset.spriteId
          ? LAYER_TARGETS.GROUND
          : LAYER_TARGETS.NONE;

  return {
    id: rawPreset.id || `brush-${Date.now()}`,
    name: rawPreset.name || spriteId,
    layerTarget,
    spriteId,
    walkingRule: rawPreset.blocksWalking ? COLLISION_RULES.BLOCK : COLLISION_RULES.ALLOW,
    flyingRule: rawPreset.blocksFlying ? COLLISION_RULES.BLOCK : COLLISION_RULES.ALLOW,
  };
}
