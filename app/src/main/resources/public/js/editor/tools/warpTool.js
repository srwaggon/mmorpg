import {WARP_ADDRESS_MODES} from "../tileBrush.js";

export class WarpTool {
  constructor(editorState, {onSetTileWarp}) {
    this.state = editorState;
    this.onSetTileWarp = onSetTileWarp;
  }

  onPointerDown(mouseEvent, {tileCoordinate}) {
    if (!tileCoordinate || !this.onSetTileWarp) {
      return;
    }

    if (mouseEvent.button === 2) {
      this.onSetTileWarp(tileCoordinate.tileX, tileCoordinate.tileY, null);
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
      this.onSetTileWarp(tileCoordinate.tileX, tileCoordinate.tileY, {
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

    this.onSetTileWarp(tileCoordinate.tileX, tileCoordinate.tileY, {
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

  onSample(_mouseEvent, {sampledTile, currentMap, tileCoordinate}) {
    if (sampledTile && tileCoordinate) {
      this.state.sampleWarpFromTile(sampledTile, currentMap, tileCoordinate.tileX, tileCoordinate.tileY);
    }
  }
}
