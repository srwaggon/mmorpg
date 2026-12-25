import {
  TOOL_MODES,
  WARP_ADDRESS_MODES,
  formatWarpTargetLabel,
} from "../editor/tileBrush.js";

const PREVIEW_DIRECTIONS = ["DOWN", "RIGHT", "UP", "LEFT"];
const DIRECTION_CYCLE_MS = 650;

export class EditorHudRenderer {
  constructor(context, spriteRegistry = null) {
    this.context = context;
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


  renderScreenOverlay(editor, currentMap, playerActor, canvasWidth, canvasHeight) {
    if (!editor.enabled) {
      const {context} = this;
      context.save();
      context.font = "13px monospace";
      context.fillStyle = "#94a3b8";
      context.fillText("[E] Map Editor: OFF", 14, canvasHeight - 16);
      context.restore();
      return;
    }

    this.#drawInspector(currentMap, playerActor, editor.hoveredTile);
  }

  #drawInspector(currentMap, playerActor, hoveredTile) {
    const {context} = this;
    const lines = this.#buildInspectorLines(currentMap, playerActor, hoveredTile);

    context.save();
    context.font = "12px monospace";

    const padding = 10;
    const lineHeight = 16;
    const maxLineWidth = lines.reduce(
        (widest, line) => Math.max(widest, context.measureText(line).width),
        0
    );
    const boxX = 10;
    const boxY = 10;
    const boxWidth = Math.ceil(maxLineWidth + padding * 2);
    const boxHeight = lines.length * lineHeight + padding * 2 - 4;

    context.fillStyle = "rgba(15, 23, 42, 0.85)";
    context.fillRect(boxX, boxY, boxWidth, boxHeight);

    context.strokeStyle = "rgba(250, 204, 21, 0.45)";
    context.lineWidth = 1;
    context.strokeRect(boxX, boxY, boxWidth, boxHeight);

    context.fillStyle = "#f8fafc";
    lines.forEach((line, index) => {
      context.fillText(line, boxX + padding, boxY + padding + 10 + index * lineHeight);
    });

    context.restore();
  }

  #buildInspectorLines(currentMap, playerActor, hoveredTile) {
    const tileSize = currentMap?.tileSize ?? 32;
    const mapLabel = currentMap ? currentMap.mapId : "none";
    const worldLabel = currentMap?.worldCoordinate
        ? `${currentMap.worldCoordinate.worldId} (${currentMap.worldCoordinate.x}, ${currentMap.worldCoordinate.y})`
        : "unlinked";

    const lines = [
      `Map:    ${mapLabel}`,
      `World:  ${worldLabel}`,
      `Player: ${this.#formatPlayerLabel(playerActor, tileSize)}`,
      `Cursor: ${this.#formatCursorLabel(hoveredTile)}`,
      `Tile:   ${this.#formatTileLabel(currentMap, hoveredTile)}`,
    ];

    const warpLine = this.#formatWarpLine(currentMap, hoveredTile);
    if (warpLine) {
      lines.push(warpLine);
    }

    const spawnLine = this.#formatSpawnLine(currentMap, hoveredTile);
    if (spawnLine) {
      lines.push(spawnLine);
    }


    return lines;
  }

  #formatPlayerLabel(playerActor, tileSize) {
    if (!playerActor) {
      return "none";
    }
    const centerX = playerActor.x + (playerActor.width ?? 0) / 2;
    const centerY = playerActor.y + (playerActor.height ?? 0) / 2;
    const playerTileX = Math.floor(centerX / tileSize);
    const playerTileY = Math.floor(centerY / tileSize);
    return `tile (${playerTileX}, ${playerTileY}) | px (${Math.round(playerActor.x)}, ${Math.round(
        playerActor.y)})`;
  }

  #formatCursorLabel(hoveredTile) {
    if (!hoveredTile) {
      return "--";
    }
    return `tile (${hoveredTile.tileX}, ${hoveredTile.tileY}) | px (${hoveredTile.worldX}, ${hoveredTile.worldY})`;
  }

  #formatTileLabel(currentMap, hoveredTile) {
    if (!hoveredTile || !currentMap) {
      return "--";
    }
    const inspectedTile = currentMap.tiles[hoveredTile.tileY]?.[hoveredTile.tileX];
    if (!inspectedTile) {
      return "--";
    }
    const groundName = inspectedTile.spriteId || "none";
    const foregroundSuffix = inspectedTile.foregroundSpriteId
        ? ` + ${inspectedTile.foregroundSpriteId}`
        : "";
    const flags = [];
    if (inspectedTile.blocksWalking) {
      flags.push("blocked");
    }
    if (inspectedTile.blocksFlying) {
      flags.push("no-fly");
    }
    const statusLabel = flags.length > 0 ? flags.join(", ") : "open";
    return `${groundName}${foregroundSuffix} [${statusLabel}]`;
  }

  #formatWarpLine(currentMap, hoveredTile) {
    if (!hoveredTile || !currentMap) {
      return null;
    }

    const warpTarget = currentMap.tiles[hoveredTile.tileY]?.[hoveredTile.tileX]?.warpTarget;
    if (!warpTarget) {
      return null;
    }
    return `Warp:   ${formatWarpTargetLabel(warpTarget)}`;
  }

  #formatSpawnLine(currentMap, hoveredTile) {
    if (!hoveredTile || !Array.isArray(currentMap?.spawns)) {
      return null;
    }
    const spawn = currentMap.spawns.find(
        (candidate) => candidate.tileX === hoveredTile.tileX && candidate.tileY === hoveredTile.tileY
    );
    if (!spawn) {
      return null;
    }
    const label = spawn.nameOverride ? `${spawn.nameOverride} (${spawn.templateId})` : spawn.templateId;
    return `Spawn:  ${label}`;
  }

}
