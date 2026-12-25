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
    const {context} = this;
    const barY = canvasHeight - 16;

    context.font = "13px monospace";

    if (!editor.enabled) {
      context.fillStyle = "#94a3b8";
      context.fillText("[E] Map Editor: OFF", 14, barY);
      return;
    }

    this.#drawInspector(currentMap, playerActor, editor.hoveredTile);

    const brushListText = editor.brushes
        .map((brush, index) => {
          const prefix = index === editor.selectedBrushIndex ? ">" : " ";
          return `${prefix}[${index + 1}] ${brush.label}`;
        })
        .join("  ");

    const hoveredWarpLabel = this.#formatHoveredWarp(editor.hoveredTile, currentMap);
    const actionHint = this.#resolveActionHint(editor);

    context.fillStyle = "rgba(15, 23, 42, 0.85)";
    context.fillRect(8, canvasHeight - 34, canvasWidth - 16, 26);

    context.fillStyle = "#facc15";
    context.fillText(
        `EDITOR [E]  |  ${brushListText}  |  ${actionHint}  |  MMB/Alt+LMB: Pick${hoveredWarpLabel}`,
        16,
        barY
    );
  }

  #resolveActionHint(editor) {
    const mode = editor.activeBrush.mode;
    if (mode === "warp") {
      return "LMB: Set Warp | RMB: Clear";
    }
    if (mode === "block") {
      return "LMB: Block | RMB: Clear";
    }
    if (mode === "nofly") {
      return "LMB: No-Fly | RMB: Clear";
    }
    if (mode === "sprite") {
      return `LMB: Set Sprite (${editor.selectedSpriteId})`;
    }
    if (mode === "foreground") {
      return `LMB: Set Foreground (${editor.selectedSpriteId}) | RMB: Clear`;
    }
    if (mode === "preset") {
      const {name, blocksWalking, blocksFlying} = editor.activePreset;
      const flags = [blocksWalking ? "BLK" : null, blocksFlying ? "FLY" : null].filter(Boolean);
      const flagText = flags.length > 0 ? ` [${flags.join("+")}]` : " [open]";
      return `LMB: Stamp ${name}${flagText}`;
    }
    return "LMB: Paint";
  }

  #formatHoveredWarp(hoveredTile, currentMap) {
    if (!hoveredTile || !currentMap) {
      return "";
    }
    const tile = currentMap.tiles[hoveredTile.tileY]?.[hoveredTile.tileX];
    if (!tile?.warpTarget) {
      return "";
    }
    const {targetMapId, targetTileX, targetTileY} = tile.warpTarget;
    return `  |  Warp -> ${targetMapId} (${targetTileX}, ${targetTileY})`;
  }

  #drawInspector(currentMap, playerActor, hoveredTile) {
    const {context} = this;
    const tileSize = currentMap?.tileSize ?? 32;

    const mapLabel = currentMap ? currentMap.mapId : "none";
    const worldLabel = currentMap?.worldCoordinate
        ? `${currentMap.worldCoordinate.worldId} (${currentMap.worldCoordinate.x}, ${currentMap.worldCoordinate.y})`
        : "unlinked";

    let playerLabel = "none";
    if (playerActor) {
      const centerX = playerActor.x + (playerActor.width ?? 0) / 2;
      const centerY = playerActor.y + (playerActor.height ?? 0) / 2;
      const playerTileX = Math.floor(centerX / tileSize);
      const playerTileY = Math.floor(centerY / tileSize);
      playerLabel = `tile (${playerTileX}, ${playerTileY}) | px (${Math.round(playerActor.x)}, ${Math.round(playerActor.y)})`;
    }

    let cursorLabel = "--";
    let tileLabel = "--";
    if (hoveredTile) {
      cursorLabel = `tile (${hoveredTile.tileX}, ${hoveredTile.tileY}) | px (${hoveredTile.worldX}, ${hoveredTile.worldY})`;
      const inspectedTile = currentMap?.tiles[hoveredTile.tileY]?.[hoveredTile.tileX];
      if (inspectedTile) {
        const groundName = inspectedTile.spriteId || "none";
        const foregroundSuffix = inspectedTile.foregroundSpriteId
            ? ` + ${inspectedTile.foregroundSpriteId}`
            : "";
        const flags = [];
        if (inspectedTile.blocksWalking) flags.push("blocked");
        if (inspectedTile.blocksFlying) flags.push("no-fly");
        const statusLabel = flags.length > 0 ? flags.join(", ") : "open";
        tileLabel = `${groundName}${foregroundSuffix} [${statusLabel}]`;
      }
    }

    const lines = [
      `Map:    ${mapLabel}`,
      `World:  ${worldLabel}`,
      `Player: ${playerLabel}`,
      `Cursor: ${cursorLabel}`,
      `Tile:   ${tileLabel}`,
    ];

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
}
