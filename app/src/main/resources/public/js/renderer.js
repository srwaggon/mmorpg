import {BUBBLE_FONT, wrapBubbleLines} from "./speechBubbles.js";

export class CanvasRenderer {
  constructor(canvas, sprites) {
    this.canvas = canvas;
    this.sprites = sprites;
    this.context = canvas.getContext("2d");
    this.context.imageSmoothingEnabled = false;
    this.showHitboxes = false;
  }

  render({
    actors,
    camera,
    editor,
    effects,
    map,
    nowMs,
    playerActorId,
    projectiles,
    speechBubbles,
    targetActorId = null,
  }) {

    const {context, canvas} = this;
    context.clearRect(0, 0, canvas.width, canvas.height);

    context.save();
    context.translate(-Math.round(camera.x), -Math.round(camera.y));

    const playerActor = actors.find(actor => actor.id === playerActorId) ?? null;

    this.#drawTileMap(map, camera, editor.enabled, nowMs);
    this.#drawEditorCursor(map, editor);
    const actorBoundsById = this.#drawActors(actors, playerActorId, targetActorId, nowMs);
    this.#drawProjectiles(projectiles, nowMs);
    this.#drawSlashes(effects.slashes, nowMs);
    this.#drawFloatingTexts(effects.floatingTexts);
    this.#drawSpeechBubbles(actors, actorBoundsById, speechBubbles, camera, nowMs);

    context.restore();

    this.#drawEditorHud(editor, map, playerActor);
  }

  #drawTileMap(map, camera, showGrid, now) {
    if (!map) {
      return;
    }
    const {context, canvas} = this;
    const {tileSize, tiles} = map;

    const startColumn = Math.max(0, Math.floor(camera.x / tileSize));
    const endColumn = Math.min(tiles[0].length - 1,
        Math.floor((camera.x + canvas.width) / tileSize));
    const startRow = Math.max(0, Math.floor(camera.y / tileSize));
    const endRow = Math.min(tiles.length - 1, Math.floor((camera.y + canvas.height) / tileSize));

    for (let row = startRow; row <= endRow; row++) {
      for (let column = startColumn; column <= endColumn; column++) {
        const tile = tiles[row][column];
        const pixelX = column * tileSize;
        const pixelY = row * tileSize;

        const bitmask = this.#computeCardinalMask(tiles, row, column, tile.spriteId);

        const drewSprite = this.sprites.draw(context, tile.spriteId, pixelX, pixelY, tileSize,
            tileSize,
            {now, bitmask});
        if (!drewSprite) {
          context.fillStyle = tile.type === "WALL" ? "#334155" : "#1e293b";
          context.fillRect(pixelX, pixelY, tileSize, tileSize);
        }

        if (tile.warpTarget) {
          this.#drawWarpOverlay(tile, pixelX, pixelY, tileSize, showGrid, now);
        }
        if (showGrid) {
          if (tile.blocksWalking) {
            this.#drawBlockedOverlay(pixelX, pixelY, tileSize);
          }
          if (tile.blocksFlying) {
            this.#drawNoFlyOverlay(pixelX, pixelY, tileSize);
          }
          context.strokeStyle = "rgba(148, 163, 184, 0.25)";
          context.lineWidth = 1;
          context.strokeRect(pixelX, pixelY, tileSize, tileSize);
        }
      }
    }
  }

  #drawWarpOverlay(tile, pixelX, pixelY, tileSize, showEditorBadge, now) {
    const {context} = this;
    const pulse = 0.22 + 0.1 * Math.sin(now / 260);
    const centerX = pixelX + tileSize / 2;
    const centerY = pixelY + tileSize / 2;
    const radius = tileSize * 0.34;

    context.save();

    // Soft purple tile tint + pulsing portal ring
    context.fillStyle = `rgba(168, 85, 247, ${pulse})`;
    context.fillRect(pixelX, pixelY, tileSize, tileSize);

    context.beginPath();
    context.arc(centerX, centerY, radius, 0, Math.PI * 2);
    context.strokeStyle = "rgba(216, 180, 254, 0.85)";
    context.lineWidth = 2;
    context.stroke();

    if (showEditorBadge) {
      context.font = "bold 11px monospace";
      context.textAlign = "center";
      context.textBaseline = "middle";
      context.fillStyle = "#faf5ff";
      context.fillText("W", centerX, centerY);
    }

    context.restore();
  }

  #drawBlockedOverlay(pixelX, pixelY, tileSize) {
    const {context} = this;
    context.save();
    context.fillStyle = "rgba(239, 68, 68, 0.24)";
    context.fillRect(pixelX, pixelY, tileSize, tileSize);

    // Interior red 'X' for ground/walk blocking
    const inset = 6;
    context.strokeStyle = "rgba(248, 113, 113, 0.85)";
    context.lineWidth = 2;
    context.beginPath();
    context.moveTo(pixelX + inset, pixelY + inset);
    context.lineTo(pixelX + tileSize - inset, pixelY + tileSize - inset);
    context.moveTo(pixelX + tileSize - inset, pixelY + inset);
    context.lineTo(pixelX + inset, pixelY + tileSize - inset);
    context.stroke();

    context.restore();
  }

  #drawNoFlyOverlay(pixelX, pixelY, tileSize) {
    const {context} = this;
    context.save();

    // Subtle cyan tint only if not already tinted red, plus outer dashed cyan border
    context.fillStyle = "rgba(56, 189, 248, 0.14)";
    context.fillRect(pixelX, pixelY, tileSize, tileSize);

    context.setLineDash([4, 3]);
    context.strokeStyle = "rgba(56, 189, 248, 0.95)";
    context.lineWidth = 2;
    context.strokeRect(pixelX + 2, pixelY + 2, tileSize - 4, tileSize - 4);

    context.restore();
  }

  #computeCardinalMask(tiles, row, column, spriteId) {
    const height = tiles.length;
    const width = tiles[0].length;
    let mask = 0;
    mask |= this.#computeCardinalMaskNorth(row, tiles, column, spriteId);
    mask |= this.#computeCardinalMaskEast(column, width, tiles, row, spriteId);
    mask |= this.#computeCardinalMaskSouth(row, height, tiles, column, spriteId);
    mask |= this.#computerCardinalMaskWest(column, tiles, row, spriteId);
    return mask;
  }

  #computeCardinalMaskNorth(row, tiles, column, spriteId) {
    return (row === 0 || tiles[row - 1][column].spriteId === spriteId) ? 1 : 0;
  }

  #computeCardinalMaskEast(column, width, tiles, row, spriteId) {
    return (column === width - 1 || tiles[row][column + 1].spriteId === spriteId) ? 2 : 0;
  }

  #computeCardinalMaskSouth(row, height, tiles, column, spriteId) {
    return (row === height - 1 || tiles[row + 1][column].spriteId === spriteId) ? 4 : 0;
  }

  #computerCardinalMaskWest(column, tiles, row, spriteId) {
    return (column === 0 || tiles[row][column - 1].spriteId === spriteId) ? 8 : 0;
  }

  #drawActors(actors, playerActorId, targetActorId, now) {
    const {context} = this;

    const actorBoundsById = new Map();
    context.font = "11px monospace";
    context.textAlign = "center";

    const sortedActors = [...actors].sort(
        (first, second) => (first.y + first.height) - (second.y + second.height)
    );

    for (const actor of sortedActors) {
      const footBounds = this.#computeActorFootBounds(actor);

      if (actor.id === targetActorId) {
        const ringColor = this.#resolveTargetColor(actor, playerActorId);
        this.#drawTargetRing(footBounds, ringColor);
      }

      const {drewSprite, bounds} = this.sprites.drawAnchored(context, actor.spriteId, {
        nowMs: now,
        facing: actor.facing,
        isMoving: actor.isMoving,
        hitboxX: actor.x,
        hitboxY: actor.y,
        hitboxWidth: actor.width,
        hitboxHeight: actor.height,
        renderWidth: actor.renderWidth,
        renderHeight: actor.renderHeight,
        anchor: actor.anchor
      });
      actorBoundsById.set(actor.id, bounds);

      if (!drewSprite) {
        context.fillStyle = actor.color;
        context.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        this.#drawFacingIndicator(actor, bounds);
        this.#drawPlayerOutline(actor, playerActorId, context, bounds);
      }

      this.#drawHealthBar(bounds.x, bounds.y, bounds.width, actor.hitPoints,
          actor.hitPointsMaximum);

      this.#drawName({factions: actor.factions, name: actor.name, x: actor.x, y: bounds.y});

      if (this.showHitboxes) {
        context.strokeStyle = "#38bdf8";
        context.lineWidth = 1;
        context.strokeRect(actor.x, actor.y, actor.width, actor.height);
      }
    }
    context.textAlign = "left";
    return actorBoundsById;
  }

  #drawPlayerOutline(actor, playerActorId, context, bounds) {
    if (actor.id === playerActorId) {
      context.strokeStyle = "#ffffff";
      context.lineWidth = 2;
      context.strokeRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }
  }

  #computeActorFootBounds(actor) {
    const width = actor.renderWidth || actor.width || 24;
    const height = actor.renderHeight || actor.height || 24;
    const centerX = actor.x + (actor.width || width) / 2;
    const footY = actor.y + (actor.height || height);
    return {centerX, footY, width};
  }

  #resolveTargetColor(actor, playerActorId) {
    const factions = Array.isArray(actor.factions) ? actor.factions : [];
    if (actor.id === playerActorId) {
      return {stroke: "#ffffff", fill: "rgb(255 255 255 / 0.18)"};
    }
    if (factions.includes("monster")) {
      return {stroke: "#ef4444", fill: "rgba(239, 68, 68, 0.18)"};
    }
    if (factions.includes("player") || factions.includes("friendly")) {
      return {stroke: "#22c55e", fill: "rgba(34, 197, 94, 0.18)"};
    }
    return {stroke: "#eab308", fill: "rgba(234, 179, 8, 0.18)"};
  }

  #drawTargetRing({centerX, footY, width}, {stroke, fill}) {
    const {context} = this;
    const radiusX = Math.max(14, width * 0.58);
    const radiusY = Math.max(6, radiusX * 0.42);

    context.save();
    context.beginPath();
    context.ellipse(centerX, footY, radiusX, radiusY, 0, 0, Math.PI * 2);
    context.fillStyle = fill;
    context.fill();
    context.lineWidth = 2;
    context.strokeStyle = stroke;
    context.stroke();
    context.restore();
  }

  #drawHealthBar(x, y, width, hp, maxHp) {
    const {context} = this;
    const percent = Math.max(0, hp / maxHp);
    context.fillStyle = "#FFFFFF";
    context.fillRect(x - 1, y - 11, width + 2, 7);
    context.fillStyle = "#450a0a";
    context.fillRect(x, y - 10, width, 5);
    context.fillStyle = "#22c55e";
    context.fillRect(x, y - 10, width * percent, 5);
  }

  #drawName({factions, name, x, y}) {
    const {context} = this;

    context.lineWidth = 4;
    context.lineJoin = "round";

    context.strokeStyle = factions.includes("monster") ? "#2c2c2c" : "#2c2c2c";
    context.strokeText(name, x + 12, y - 15);

    context.fillStyle = factions.includes("monster") ? "#ff8383" : "#ffffff";
    context.fillText(name, x + 12, y - 15);
  }

  #drawFacingIndicator(actor, bounds) {
    const {context} = this;
    const centerX = bounds.x + bounds.width / 2;
    const centerY = bounds.y + bounds.height / 2;
    const offsetDistanceX = Math.max(6, bounds.width / 2 - 4);
    const offsetDistanceY = Math.max(6, bounds.height / 2 - 4);

    const offsets = {
      RIGHT: [offsetDistanceX, 0],
      LEFT: [-offsetDistanceX, 0],
      DOWN: [0, offsetDistanceY],
      UP: [0, -offsetDistanceY]
    };

    const [offsetX, offsetY] = offsets[actor.facing] || [0, 0];
    context.fillStyle = "#ffffff";
    context.fillRect(centerX + offsetX - 3, centerY + offsetY - 3, 6, 6);
  }

  #drawSlashes(slashes, now) {
    const {context} = this;
    for (const slash of slashes) {
      const alpha = Math.max(0, (slash.expiresAt - now) / 140);
      context.save();
      context.beginPath();
      context.moveTo(slash.x, slash.y);
      context.arc(slash.x, slash.y, slash.radius, slash.angle - 0.96, slash.angle + 0.96);
      context.closePath();
      context.fillStyle = `rgba(255, 255, 255, ${alpha * 0.35})`;
      context.fill();
      context.strokeStyle = `rgba(255, 255, 255, ${alpha * 0.85})`;
      context.lineWidth = 2;
      context.stroke();
      context.restore();
    }
  }

  #drawProjectiles(projectiles, now) {
    const {context} = this;

    for (const projectile of projectiles) {
      const {drewSprite, bounds} = this.sprites.drawAnchored(
          context,
          projectile.spriteId,
          {
            nowMs: now,
            facing: projectile.facing,
            isMoving: projectile.isMoving,
            hitboxX: projectile.x,
            hitboxY: projectile.y,
            hitboxWidth: projectile.width,
            hitboxHeight: projectile.height,
            renderWidth: projectile.renderWidth,
            renderHeight: projectile.renderHeight,
            anchor: projectile.anchor
          });
    }
  }

  #drawFloatingTexts(floatingTexts) {
    const {context} = this;
    context.font = "bold 14px monospace";
    context.textAlign = "center";

    context.lineWidth = 4;
    context.lineJoin = "round";

    for (const floatingText of floatingTexts) {
      const {text, x, y} = floatingText;

      context.strokeStyle = "#2c2c2c";
      context.strokeText(text, x, y);

      context.fillStyle = "#ff8383";
      context.fillText(text, x, y);
    }
    context.textAlign = "left";
  }

  #drawSpeechBubbles(actors, actorBoundsById, speechBubbles, camera, now) {
    if (!speechBubbles) {
      return;
    }

    speechBubbles.pruneExpired(now);

    const {context, canvas} = this;
    const paddingX = 8;
    const paddingY = 5;
    const lineHeight = 15;
    const tailHeight = 6;
    const cornerRadius = 6;
    const nameClearancePx = 28;
    const maxTextWidth = 180;
    const marginPx = 4;

    const minWorldX = camera.x + marginPx;
    const maxWorldX = camera.x + canvas.width - marginPx;

    for (const actor of actors) {
      const bubble = speechBubbles.getActiveBubble(actor.id, now);
      if (!bubble) {
        continue;
      }

      const bounds = actorBoundsById.get(actor.id);
      const anchorX = bounds ? bounds.x + bounds.width / 2 : actor.x + actor.width / 2;
      const topY = bounds ? bounds.y : actor.y;

      const lines = wrapBubbleLines(context, bubble.text, maxTextWidth, BUBBLE_FONT);

      context.save();
      context.font = BUBBLE_FONT;

      const widestLine = lines.reduce(
          (maxWidth, line) => Math.max(maxWidth, context.measureText(line).width),
          0
      );

      const boxWidth = Math.min(
          Math.ceil(widestLine + paddingX * 2),
          Math.max(40, maxWorldX - minWorldX)
      );
      const boxHeight = Math.ceil(lines.length * lineHeight + paddingY * 2);

      let boxX = Math.round(anchorX - boxWidth / 2);
      if (boxWidth <= maxWorldX - minWorldX) {
        boxX = Math.max(minWorldX, Math.min(boxX, maxWorldX - boxWidth));
      }
      const boxY = Math.round(topY - nameClearancePx - boxHeight - tailHeight);

      const tailCenterX = Math.max(
          boxX + cornerRadius + 5,
          Math.min(anchorX, boxX + boxWidth - cornerRadius - 5)
      );
      const bubbleCenterX = boxX + boxWidth / 2;

      const fillColor = "rgba(248, 250, 252, 0.8)";
      const outlineColor = "#0f172a";
      const textColor = resolveBubbleTextColor(bubble);

      context.globalAlpha = bubble.opacity;

      // Body
      context.fillStyle = fillColor;
      context.strokeStyle = outlineColor;
      context.lineWidth = 2;
      drawRoundedRect(context, boxX, boxY, boxWidth, boxHeight, cornerRadius);
      context.fill();
      context.stroke();

      // Tail (fill + outline so the seam reads cleanly)
      context.beginPath();
      context.moveTo(tailCenterX - 5, boxY + boxHeight);
      context.lineTo(tailCenterX + 5, boxY + boxHeight);
      context.lineTo(tailCenterX, boxY + boxHeight + tailHeight);
      context.closePath();
      context.fillStyle = fillColor;
      context.fill();
      context.strokeStyle = outlineColor;
      context.lineWidth = 1.5;
      context.stroke();

      // Text
      context.textAlign = "center";
      context.textBaseline = "middle";
      context.fillStyle = textColor;

      lines.forEach((line, index) => {
        const textY = boxY + paddingY + lineHeight * (index + 0.5);
        context.fillText(line, bubbleCenterX, textY);
      });

      context.restore();
    }
  }

  #drawEditorCursor(currentMap, editor) {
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

  #drawEditorHud(editor, currentMap, playerActor) {
    const {context, canvas} = this;
    const barY = canvas.height - 16;

    context.font = "13px monospace";

    if (!editor.enabled) {
      context.fillStyle = "#94a3b8";
      context.fillText("[E] Map Editor: OFF", 14, barY);
      return;
    }

    this.#drawEditorInspector(currentMap, playerActor, editor.hoveredTile);

    const brushListText = editor.brushes
        .map((brush, index) => {
          const prefix = index === editor.selectedBrushIndex ? ">" : " ";
          return `${prefix}[${index + 1}] ${brush.label}`;
        })
        .join("  ");

    let hoveredWarpLabel = "";
    if (editor.hoveredTile && currentMap) {
      const {tileX, tileY} = editor.hoveredTile;
      const hoveredTile = currentMap.tiles[tileY]?.[tileX];
      if (hoveredTile?.warpTarget) {
        const {targetMapId, targetTileX, targetTileY} = hoveredTile.warpTarget;
        hoveredWarpLabel = `  |  Warp -> ${targetMapId} (${targetTileX}, ${targetTileY})`;
      }
    }

    let actionHint = "LMB: Paint";
    if (editor.activeBrush.mode === "warp") {
      actionHint = "LMB: Set Warp | RMB: Clear";
    } else if (editor.activeBrush.mode === "block") {
      actionHint = "LMB: Block | RMB: Clear";
    } else if (editor.activeBrush.mode === "nofly") {
      actionHint = "LMB: No-Fly | RMB: Clear";
    } else if (editor.activeBrush.mode === "sprite") {
      actionHint = `LMB: Set Sprite (${editor.selectedSpriteId})`;
    } else if (editor.activeBrush.mode === "preset") {
      const {name, blocksWalking, blocksFlying} = editor.activePreset;
      const flags = [blocksWalking ? "BLK" : null, blocksFlying ? "FLY" : null].filter(Boolean);
      const flagText = flags.length > 0 ? ` [${flags.join("+")}]` : " [open]";
      actionHint = `LMB: Stamp ${name}${flagText}`;
    }

    context.fillStyle = "rgba(15, 23, 42, 0.85)";
    context.fillRect(8, canvas.height - 34, canvas.width - 16, 26);

    context.fillStyle = "#facc15";
    context.fillText(
        `EDITOR [E]  |  ${brushListText}  |  ${actionHint}  |  MMB/Alt+LMB: Pick${hoveredWarpLabel}`,
        16,
        barY
    );
  }

  #drawEditorInspector(currentMap, playerActor, hoveredTile) {
    const {context, canvas} = this;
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
      playerLabel =
          `tile (${playerTileX}, ${playerTileY}) | px (${Math.round(playerActor.x)}, ${Math.round(
              playerActor.y)})`;
    }

    let cursorLabel = "--";
    let tileLabel = "--";
    if (hoveredTile) {
      cursorLabel =
          `tile (${hoveredTile.tileX}, ${hoveredTile.tileY}) | px (${hoveredTile.worldX}, ${hoveredTile.worldY})`;
      const inspectedTile = currentMap?.tiles[hoveredTile.tileY]?.[hoveredTile.tileX];
      if (inspectedTile) {
        const spriteName = inspectedTile.spriteId || "none";
        const flags = [];
        if (inspectedTile.blocksWalking) {
          flags.push("blocked");
        }
        if (inspectedTile.blocksFlying) {
          flags.push("no-fly");
        }
        const statusLabel = flags.length > 0 ? flags.join(", ") : "open";
        tileLabel = `${spriteName} [${statusLabel}]`;
      }
    }

    const lines = [
      `Map:    ${mapLabel}`,
      `World:  ${worldLabel}`,
      `Player: ${playerLabel}`,
      `Cursor: ${cursorLabel}`,
      `Tile:   ${tileLabel}`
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

  toggleHitboxes() {
    this.showHitboxes = !this.showHitboxes;
  }
}

function drawRoundedRect(context, x, y, width, height, radius) {
  const r = Math.min(radius, width / 2, height / 2);
  context.beginPath();
  context.moveTo(x + r, y);
  context.arcTo(x + width, y, x + width, y + height, r);
  context.arcTo(x + width, y + height, x, y + height, r);
  context.arcTo(x, y + height, x, y, r);
  context.arcTo(x, y, x + width, y, r);
  context.closePath();
}

const BUBBLE_TEXT_BY_CHANNEL = {
  YELL: "#b91c1c", // high-contrast crimson on light bubble fill
};

function srgbChannelToLinear(channel) {
  return channel <= 0.04045
      ? channel / 12.92
      : ((channel + 0.055) / 1.055) ** 2.4;
}

export function resolveBubbleTextColor(packetOrColor, fallbackColorHex) {
  const channelId = typeof packetOrColor === "object" && packetOrColor !== null
      ? packetOrColor.channelId
      : null;
  if (channelId && BUBBLE_TEXT_BY_CHANNEL[channelId]) {
    return BUBBLE_TEXT_BY_CHANNEL[channelId];
  }

  const rawHex = typeof packetOrColor === "string"
      ? packetOrColor
      : packetOrColor?.colorHex ?? fallbackColorHex;

  if (typeof rawHex !== "string") {
    return "#0f172a";
  }
  const normalized = rawHex.trim().replace(/^#/, "");
  if (!/^[0-9a-fA-F]{6}$/.test(normalized)) {
    return "#0f172a";
  }

  const red = srgbChannelToLinear(parseInt(normalized.slice(0, 2), 16) / 255);
  const green = srgbChannelToLinear(parseInt(normalized.slice(2, 4), 16) / 255);
  const blue = srgbChannelToLinear(parseInt(normalized.slice(4, 6), 16) / 255);

  const luminance = 0.2126 * red + 0.7152 * green + 0.0722 * blue;
  // On #f8fafc (~0.95 luminance), pastel/mid-tone colors still lose punch.
  return luminance > 0.22 ? "#0f172a" : `#${normalized}`;
}
