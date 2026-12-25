export class TileMapRenderer {
  constructor(context, spriteRegistry) {
    this.context = context;
    this.sprites = spriteRegistry;
  }

  renderGround(map, camera, canvasWidth, canvasHeight, nowMs) {
    if (!map) {
      return;
    }

    const {context} = this;
    const {tileSize, tiles} = map;
    const {startRow, endRow, startColumn, endColumn} = this.#visibleTileBounds(
        map, camera, canvasWidth, canvasHeight
    );

    for (let row = startRow; row <= endRow; row++) {
      for (let column = startColumn; column <= endColumn; column++) {
        const tile = tiles[row][column];
        const pixelX = column * tileSize;
        const pixelY = row * tileSize;

        const bitmask = this.#computeCardinalMask(
            tiles, row, column, tile.spriteId, candidate => candidate.spriteId
        );
        const drewSprite = this.sprites.draw(
            context,
            tile.spriteId,
            pixelX,
            pixelY,
            tileSize,
            tileSize,
            {nowMs, bitmask}
        );

        if (!drewSprite) {
          context.fillStyle = tile.type === "WALL" ? "#334155" : "#1e293b";
          context.fillRect(pixelX, pixelY, tileSize, tileSize);
        }
      }
    }
  }

  renderForeground(map, camera, canvasWidth, canvasHeight, nowMs) {
    if (!map) {
      return;
    }

    const {context} = this;
    const {tileSize, tiles} = map;
    const {startRow, endRow, startColumn, endColumn} = this.#visibleTileBounds(
        map, camera, canvasWidth, canvasHeight
    );

    for (let row = startRow; row <= endRow; row++) {
      for (let column = startColumn; column <= endColumn; column++) {
        const tile = tiles[row][column];
        if (!tile.foregroundSpriteId) {
          continue;
        }

        const pixelX = column * tileSize;
        const pixelY = row * tileSize;
        const bitmask = this.#computeCardinalMask(
            tiles, row, column, tile.foregroundSpriteId, candidate => candidate.foregroundSpriteId
        );

        this.sprites.draw(
            context,
            tile.foregroundSpriteId,
            pixelX,
            pixelY,
            tileSize,
            tileSize,
            {nowMs, bitmask}
        );
      }
    }
  }

  renderOverlays(map, camera, canvasWidth, canvasHeight, showEditorOverlays, nowMs) {
    if (!map) {
      return;
    }

    const {context} = this;
    const {tileSize, tiles} = map;
    const {startRow, endRow, startColumn, endColumn} = this.#visibleTileBounds(
        map, camera, canvasWidth, canvasHeight
    );

    for (let row = startRow; row <= endRow; row++) {
      for (let column = startColumn; column <= endColumn; column++) {
        const tile = tiles[row][column];
        const pixelX = column * tileSize;
        const pixelY = row * tileSize;

        if (tile.warpTarget) {
          this.#drawWarpOverlay(pixelX, pixelY, tileSize, showEditorOverlays, nowMs);
        }

        if (showEditorOverlays) {
          if (tile.blocksWalking) {
            this.#drawBlockedOverlay(pixelX, pixelY, tileSize);
          }
          if (tile.blocksFlying) {
            this.#drawNoFlyOverlay(pixelX, pixelY, tileSize);
          }
          if (tile.foregroundSpriteId) {
            this.#drawForegroundBadge(pixelX, pixelY, tileSize);
          }
          context.strokeStyle = "rgba(148, 163, 184, 0.25)";
          context.lineWidth = 1;
          context.strokeRect(pixelX, pixelY, tileSize, tileSize);
        }
      }
    }

    if (showEditorOverlays) {
      this.#renderAllSameMapWarpLinks(map);
      this.#renderAllSpawnOverlays(map);
    }
  }

  #renderAllSameMapWarpLinks(map) {
    const {tiles, tileSize} = map;
    for (let row = 0; row < tiles.length; row++) {
      for (let column = 0; column < tiles[row].length; column++) {
        const warpTarget = tiles[row][column]?.warpTarget;
        if (warpTarget && this.#targetsCurrentMap(warpTarget, map)) {
          this.#drawSameMapWarpLink(column, row, warpTarget, tileSize);
        }
      }
    }
  }

  #renderAllSpawnOverlays(map) {
    const {spawns, tileSize} = map;
    if (!Array.isArray(spawns)) {
      return;
    }
    for (const spawn of spawns) {
      const pixelX = spawn.tileX * tileSize;
      const pixelY = spawn.tileY * tileSize;
      this.#drawSpawnOverlay(pixelX, pixelY, tileSize);
    }
  }

  #drawSpawnOverlay(pixelX, pixelY, tileSize) {
    const {context} = this;
    const centerX = pixelX + tileSize / 2;
    const centerY = pixelY + tileSize / 2;
    const radius = tileSize * 0.34;

    context.save();
    context.fillStyle = "rgba(16, 185, 129, 0.22)";
    context.fillRect(pixelX, pixelY, tileSize, tileSize);

    context.beginPath();
    context.arc(centerX, centerY, radius, 0, Math.PI * 2);
    context.strokeStyle = "rgba(52, 211, 153, 0.9)";
    context.lineWidth = 2;
    context.stroke();

    context.font = "bold 11px monospace";
    context.textAlign = "center";
    context.textBaseline = "middle";
    context.fillStyle = "#ecfdf5";
    context.fillText("S", centerX, centerY);
    context.restore();
  }

  #targetsCurrentMap(warpTarget, map) {
    const {worldCoordinate, targetMapId} = warpTarget;
    if (worldCoordinate?.worldId && map.worldCoordinate) {
      return (
          worldCoordinate.worldId === map.worldCoordinate.worldId &&
          worldCoordinate.x === map.worldCoordinate.x &&
          worldCoordinate.y === map.worldCoordinate.y
      );
    }
    return Boolean(targetMapId) && targetMapId === map.mapId;
  }

  #drawSameMapWarpLink(sourceColumn, sourceRow, warpTarget, tileSize) {
    const {context} = this;
    const {targetTileX, targetTileY} = warpTarget;
    const sourceCenterX = (sourceColumn + 0.5) * tileSize;
    const sourceCenterY = (sourceRow + 0.5) * tileSize;
    const targetCenterX = (targetTileX + 0.5) * tileSize;
    const targetCenterY = (targetTileY + 0.5) * tileSize;
    const destPixelX = targetTileX * tileSize;
    const destPixelY = targetTileY * tileSize;

    context.save();

    // Dashed connector line from entrance to destination
    context.setLineDash([5, 4]);
    context.strokeStyle = "rgba(216, 180, 254, 0.85)";
    context.lineWidth = 2;
    context.beginPath();
    context.moveTo(sourceCenterX, sourceCenterY);
    context.lineTo(targetCenterX, targetCenterY);
    context.stroke();
    context.setLineDash([]);

    // Destination tile highlight + landing ring + "D" badge
    context.fillStyle = "rgba(192, 132, 252, 0.18)";
    context.fillRect(destPixelX, destPixelY, tileSize, tileSize);

    context.beginPath();
    context.arc(targetCenterX, targetCenterY, tileSize * 0.28, 0, Math.PI * 2);
    context.strokeStyle = "rgba(243, 232, 255, 0.9)";
    context.lineWidth = 1.5;
    context.stroke();

    context.font = "bold 10px monospace";
    context.textAlign = "center";
    context.textBaseline = "middle";
    context.fillStyle = "#f3e8ff";
    context.fillText("D", targetCenterX, targetCenterY);

    context.restore();
  }

  #visibleTileBounds(map, camera, canvasWidth, canvasHeight) {
    const {tileSize, tiles} = map;
    return {
      startColumn: Math.max(0, Math.floor(camera.x / tileSize)),
      endColumn: Math.min(tiles[0].length - 1, Math.floor((camera.x + canvasWidth) / tileSize)),
      startRow: Math.max(0, Math.floor(camera.y / tileSize)),
      endRow: Math.min(tiles.length - 1, Math.floor((camera.y + canvasHeight) / tileSize)),
    };
  }

  #drawForegroundBadge(pixelX, pixelY, tileSize) {
    const {context} = this;
    context.save();
    context.strokeStyle = "rgba(74, 222, 128, 0.85)";
    context.lineWidth = 1.5;
    context.strokeRect(pixelX + 1.5, pixelY + 1.5, tileSize - 3, tileSize - 3);
    context.restore();
  }

  #drawWarpOverlay(pixelX, pixelY, tileSize, showEditorBadge, nowMs) {
    const {context} = this;
    const pulse = 0.22 + 0.1 * Math.sin(nowMs / 260);
    const centerX = pixelX + tileSize / 2;
    const centerY = pixelY + tileSize / 2;
    const radius = tileSize * 0.34;

    context.save();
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
    context.fillStyle = "rgba(56, 189, 248, 0.14)";
    context.fillRect(pixelX, pixelY, tileSize, tileSize);

    context.setLineDash([4, 3]);
    context.strokeStyle = "rgba(56, 189, 248, 0.95)";
    context.lineWidth = 2;
    context.strokeRect(pixelX + 2, pixelY + 2, tileSize - 4, tileSize - 4);
    context.restore();
  }

  #computeCardinalMask(tiles, row, column, spriteId, selectSpriteId) {
    const height = tiles.length;
    const width = tiles[0].length;
    let mask = 0;
    if (row === 0 || selectSpriteId(tiles[row - 1][column]) === spriteId) {
      mask |= 1;
    }
    if (column === width - 1 || selectSpriteId(tiles[row][column + 1]) === spriteId) {
      mask |= 2;
    }
    if (row === height - 1 || selectSpriteId(tiles[row + 1][column]) === spriteId) {
      mask |= 4;
    }
    if (column === 0 || selectSpriteId(tiles[row][column - 1]) === spriteId) {
      mask |= 8;
    }
    return mask;
  }
}
