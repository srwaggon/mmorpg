export function resolvePropPlacementPoint(currentMap, worldX, worldY, {snapToGrid = true, freeOverride = false} = {}) {
  const shouldSnap = Boolean(snapToGrid) && !freeOverride;
  const tileSize = currentMap?.tileSize || 32;

  return {
    x: shouldSnap
        ? Math.floor(worldX / tileSize) * tileSize + tileSize / 2
        : Math.round(worldX),
    y: shouldSnap
        ? (Math.floor(worldY / tileSize) + 1) * tileSize
        : Math.round(worldY),
  };
}
