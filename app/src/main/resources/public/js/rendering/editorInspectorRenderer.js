import {formatWarpTargetLabel} from "../editor/tileBrush.js";

export class EditorInspectorRenderer {
  constructor(context) {
    this.context = context;
  }

  render(currentMap, playerActor, hoveredTile) {
    const {context} = this;
    const lines = this.#buildLines(currentMap, playerActor, hoveredTile);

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

  #buildLines(currentMap, playerActor, hoveredTile) {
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
    return `tile (${playerTileX}, ${playerTileY}) | px (${Math.round(playerActor.x)}, ${Math.round(playerActor.y)})`;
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
    return warpTarget ? `Warp:   ${formatWarpTargetLabel(warpTarget)}` : null;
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
