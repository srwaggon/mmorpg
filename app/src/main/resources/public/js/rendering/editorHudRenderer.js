import {TOOL_MODES, WARP_ADDRESS_MODES} from "../editor/tileBrush.js";
import {resolvePropPlacementPoint} from "../editor/propPlacement.js";
import {EditorInspectorRenderer} from "./editorInspectorRenderer.js";
import {PropRenderer} from "./propRenderer.js";

const PREVIEW_DIRECTIONS = ["DOWN", "RIGHT", "UP", "LEFT"];
const DIRECTION_CYCLE_MS = 650;

export class EditorHudRenderer {
  constructor(context, spriteRegistry = null) {
    this.context = context;
    this.spriteRegistry = spriteRegistry;
    this.propRenderer = spriteRegistry ? new PropRenderer(context, spriteRegistry) : null;
    this.inspectorRenderer = new EditorInspectorRenderer(context);
  }

  renderWorldCursor(currentMap, editor) {
    if (!editor.enabled || !currentMap) {
      return;
    }

    if (editor.toolMode === TOOL_MODES.WARP) {
      this.#drawLiveWarpPreview(currentMap, editor.warpDestination, editor.hoveredTile);
    }
    if (editor.toolMode === TOOL_MODES.SPAWN && editor.hoveredTile) {
      this.#drawSpawnGhostPreview(currentMap, editor.hoveredTile, editor.selectedSpawnTemplate);
    }
    if (editor.toolMode === TOOL_MODES.PROP && editor.hoveredTile) {
      this.#drawPropGhostPreview(
          currentMap,
          editor.hoveredTile,
          editor.selectedPropDefinition,
          editor.propSelection
      );
    }

    if (!editor.hoveredTile) {
      return;
    }

    const {context} = this;
    const {tileSize} = currentMap;
    const {tileX, tileY} = editor.hoveredTile;
    const pixelX = tileX * tileSize;
    const pixelY = tileY * tileSize;

    context.fillStyle = "rgba(250, 204, 21, 0.25)";
    context.fillRect(pixelX, pixelY, tileSize, tileSize);

    context.strokeStyle = "#facc15";
    context.lineWidth = 2;
    context.strokeRect(pixelX + 1, pixelY + 1, tileSize - 2, tileSize - 2);
  }

  renderScreenOverlay(editor, currentMap, playerActor, _canvasWidth, canvasHeight) {
    if (!editor.enabled) {
      const {context} = this;
      context.save();
      context.font = "13px monospace";
      context.fillStyle = "#94a3b8";
      context.fillText("[E] Map Editor: OFF", 14, canvasHeight - 16);
      context.restore();
      return;
    }

    this.inspectorRenderer.render(currentMap, playerActor, editor.hoveredTile);
  }

  #drawPropGhostPreview(currentMap, hoveredTile, definition, propSelection) {
    if (!definition || !this.propRenderer) {
      return;
    }

    const {x, y} = resolvePropPlacementPoint(
        currentMap,
        hoveredTile.worldX,
        hoveredTile.worldY,
        {
          snapToGrid: propSelection?.snapToGrid ?? true,
          freeOverride: Boolean(hoveredTile.shiftKey),
        }
    );

    this.propRenderer.renderGhostPreview(definition, x, y, performance.now());
  }

  #drawLiveWarpPreview(currentMap, warpDestination, hoveredTile) {
    if (!warpDestination || !this.#isDestinationOnCurrentMap(warpDestination, currentMap)) {
      return;
    }

    const {targetTileX, targetTileY} = warpDestination;
    if (!Number.isFinite(targetTileX) || !Number.isFinite(targetTileY)) {
      return;
    }

    const destTileX = Math.trunc(targetTileX);
    const destTileY = Math.trunc(targetTileY);
    if (
        destTileY < 0 ||
        destTileY >= currentMap.tiles.length ||
        destTileX < 0 ||
        destTileX >= currentMap.tiles[0].length
    ) {
      return;
    }

    const {context} = this;
    const {tileSize} = currentMap;
    const destPixelX = destTileX * tileSize;
    const destPixelY = destTileY * tileSize;
    const destCenterX = destPixelX + tileSize / 2;
    const destCenterY = destPixelY + tileSize / 2;

    context.save();

    if (hoveredTile) {
      const sourceCenterX = (hoveredTile.tileX + 0.5) * tileSize;
      const sourceCenterY = (hoveredTile.tileY + 0.5) * tileSize;

      context.setLineDash([4, 4]);
      context.strokeStyle = "rgba(250, 204, 21, 0.85)";
      context.lineWidth = 2;
      context.beginPath();
      context.moveTo(sourceCenterX, sourceCenterY);
      context.lineTo(destCenterX, destCenterY);
      context.stroke();
      context.setLineDash([]);
    }

    context.fillStyle = "rgba(250, 204, 21, 0.16)";
    context.fillRect(destPixelX, destPixelY, tileSize, tileSize);

    context.setLineDash([3, 3]);
    context.strokeStyle = "#facc15";
    context.lineWidth = 1.5;
    context.strokeRect(destPixelX + 2, destPixelY + 2, tileSize - 4, tileSize - 4);
    context.setLineDash([]);

    context.beginPath();
    context.arc(destCenterX, destCenterY, tileSize * 0.26, 0, Math.PI * 2);
    context.strokeStyle = "#fef08a";
    context.lineWidth = 1.5;
    context.stroke();

    context.font = "bold 10px monospace";
    context.textAlign = "center";
    context.textBaseline = "middle";
    context.fillStyle = "#fef08a";
    context.fillText("D", destCenterX, destCenterY);

    context.restore();
  }

  #isDestinationOnCurrentMap(warpDestination, currentMap) {
    if (warpDestination.addressMode === WARP_ADDRESS_MODES.MAP_ID) {
      return Boolean(warpDestination.targetMapId) && warpDestination.targetMapId.trim() === currentMap.mapId;
    }
    if (!currentMap.worldCoordinate || !warpDestination.worldId) {
      return false;
    }
    return (
        warpDestination.worldId.trim() === currentMap.worldCoordinate.worldId &&
        Number(warpDestination.worldX) === currentMap.worldCoordinate.x &&
        Number(warpDestination.worldY) === currentMap.worldCoordinate.y
    );
  }

  #drawSpawnGhostPreview(currentMap, hoveredTile, template) {
    if (!template || !this.spriteRegistry) {
      return;
    }

    const {tileSize} = currentMap;
    const drawWidth = template.renderWidth > 0 ? template.renderWidth : tileSize;
    const drawHeight = template.renderHeight > 0 ? template.renderHeight : tileSize;
    const pixelX = hoveredTile.tileX * tileSize + (tileSize - drawWidth) / 2;
    const pixelY = hoveredTile.tileY * tileSize + (tileSize - drawHeight) / 2;

    const nowMs = performance.now();
    const directionIndex = Math.floor(nowMs / DIRECTION_CYCLE_MS) % PREVIEW_DIRECTIONS.length;
    const facing = PREVIEW_DIRECTIONS[directionIndex];

    this.context.save();
    this.context.globalAlpha = 0.55;

    const drewSprite = template.spriteId
        ? this.spriteRegistry.draw(
            this.context,
            template.spriteId,
            pixelX,
            pixelY,
            drawWidth,
            drawHeight,
            {nowMs, facing, isMoving: true}
        )
        : false;

    if (!drewSprite) {
      this.context.fillStyle = template.color || "#64748b";
      this.context.fillRect(pixelX, pixelY, drawWidth, drawHeight);
    }

    this.context.restore();
  }
}
