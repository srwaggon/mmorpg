import {formatWarpTargetLabel} from "../editor/tileBrush.js";

export class EditorHudRenderer {
  constructor(context) {
    this.context = context;
  }

  renderWorldCursor(currentMap, editor) {
    if (!editor.enabled || !editor.hoveredTile || !currentMap) {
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
    return `Warp:   ${formatWarpTargetLabel(warpTarget)})`;
  }
}
