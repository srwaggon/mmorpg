const PREVIEW_DIRECTIONS = ["DOWN", "RIGHT", "UP", "LEFT"];
const DIRECTION_CYCLE_MS = 650;

export class SpriteRegistry {
  constructor() {
    this.imagesBySheet = new Map();
    this.pathsBySheet = new Map();
    this.spritesById = new Map();
  }

  async loadManifest(manifestUrl = "/api/sprites/manifest") {
    const response = await fetch(manifestUrl);
    if (!response.ok) {
      console.warn(`Sprite manifest not found at ${manifestUrl}; using fallback rectangles.`);
      return;
    }

    const manifest = await response.json();
    const sheetEntries = Object.entries(manifest.sheets || {});

    await Promise.all(
        sheetEntries.map(([sheetName, imagePath]) => {
          this.pathsBySheet.set(sheetName, imagePath);
          return this.#loadSheetImage(sheetName, imagePath);
        })
    );


    for (const [spriteId, definition] of Object.entries(manifest.sprites || {})) {
      this.spritesById.set(spriteId, definition);
    }
  }

  #loadSheetImage(sheetName, imagePath) {
    return new Promise((resolve) => {
      const image = new Image();
      image.onload = () => {
        this.imagesBySheet.set(sheetName, image);
        resolve();
      };
      image.onerror = () => {
        console.warn(`Failed to load sprite sheet '${sheetName}' from ${imagePath}`);
        resolve();
      };
      image.src = imagePath;
    });
  }

  getSheetsWithSprites() {
    const grouped = new Map();

    for (const [spriteId, definition] of this.spritesById.entries()) {
      const sheetName = definition.sheet;
      if (!sheetName || !this.imagesBySheet.has(sheetName)) {
        continue;
      }
      if (!grouped.has(sheetName)) {
        grouped.set(sheetName, []);
      }
      grouped.get(sheetName).push({ spriteId, definition });
    }

    return Array.from(grouped.entries()).map(([sheetName, sprites]) => ({
      sheetName,
      sheetPath: this.pathsBySheet.get(sheetName) ?? "",
      sprites,
    }));
  }

  renderThumbnail(targetCanvas, spriteId, {nowMs = 0, fallbackColor = null} = {}) {
    const context = targetCanvas.getContext("2d");
    context.imageSmoothingEnabled = false;
    context.clearRect(0, 0, targetCanvas.width, targetCanvas.height);

    const directionIndex = Math.floor(nowMs / DIRECTION_CYCLE_MS) % PREVIEW_DIRECTIONS.length;
    const facing = PREVIEW_DIRECTIONS[directionIndex];

    const drewSprite = spriteId
        ? this.draw(context, spriteId, 0, 0, targetCanvas.width, targetCanvas.height, {
          nowMs,
          bitmask: 0,
          facing,
          isMoving: true,
        })
        : false;

    if (!drewSprite && fallbackColor) {
      context.fillStyle = fallbackColor;
      context.fillRect(3, 3, targetCanvas.width - 6, targetCanvas.height - 6);
    }

    return drewSprite;
  }

  draw(context, spriteId, destinationX, destinationY, destinationWidth, destinationHeight,
       {nowMs = performance.now(), bitmask = 0, facing = "DOWN", isMoving = true} = {}) {
    const spriteDefinition = this.spritesById.get(spriteId);
    const sheetImage = spriteDefinition ? this.imagesBySheet.get(spriteDefinition.sheet) : null;
    if (!spriteDefinition || !sheetImage) {
      return false;
    }

    if (spriteDefinition.autotile4Bit) {
      const frame = this.#resolveFrameRect(spriteDefinition, nowMs, sheetImage);
      const offsetColumn = bitmask % 4;
      const offsetRow = Math.floor(bitmask / 4);
    context.drawImage(
      sheetImage,
          frame.x + offsetColumn * frame.width,
          frame.y + offsetRow * frame.height,
          frame.width,
          frame.height,
          Math.round(destinationX),
          Math.round(destinationY),
          destinationWidth,
          destinationHeight
      );
      return true;
    }

    const resolved = this.#resolveSpriteFrame(spriteId, facing, isMoving, nowMs);
    if (!resolved) {
      return false;
    }

    const {frame} = resolved;
    context.drawImage(
        resolved.sheetImage,
        frame.x,
        frame.y,
      frame.width,
      frame.height,
      Math.round(destinationX),
      Math.round(destinationY),
      destinationWidth,
      destinationHeight
    );
    return true;
  }

  drawAnchored(context, spriteId, {
    facing,
    isMoving,
    nowMs,
    hitboxX,
    hitboxY,
    hitboxWidth,
    hitboxHeight,
    renderWidth,
    renderHeight,
    anchor
  }) {
    const drawWidth = (renderWidth && renderWidth > 0) ? renderWidth : hitboxWidth;
    const drawHeight = (renderHeight && renderHeight > 0) ? renderHeight : hitboxHeight;

    const drawX = hitboxX + (hitboxWidth - drawWidth) / 2;
    const drawY = anchor === "BOTTOM_CENTER"
        ? (hitboxY + hitboxHeight) - drawHeight
        : hitboxY + (hitboxHeight - drawHeight) / 2;

    const bounds = { x: drawX, y: drawY, width: drawWidth, height: drawHeight };

    const resolved = this.#resolveSpriteFrame(spriteId, facing, isMoving, nowMs || performance.now());
    if (!resolved) {
      return { drewSprite: false, bounds };
    }

    const { sheetImage, frame } = resolved;
    context.drawImage(
        sheetImage,
        frame.x,
        frame.y,
        frame.width,
        frame.height,
        Math.round(drawX),
        Math.round(drawY),
        drawWidth,
        drawHeight
    );

    return { drewSprite: true, bounds };
  }

  #resolveSpriteFrame(spriteId, facing, isMoving, nowMs) {
    const explicitKey = this.#findExplicitOverrideKey(spriteId, facing, isMoving);
    const definition = explicitKey
        ? this.spritesById.get(explicitKey)
        : this.spritesById.get(spriteId);

    if (!definition) {
      return null;
    }

    const sheetImage = this.imagesBySheet.get(definition.sheet);
    if (!sheetImage) {
      return null;
    }

    if (definition.directionalGrid && !explicitKey) {
      return {
        sheetImage,
        frame: this.#resolveDirectionalGridFrame(definition, sheetImage, facing, isMoving, nowMs)
      };
    }

    return {
      sheetImage,
      frame: this.#resolveFrameRect(definition, nowMs, sheetImage)
    };
  }

  #findExplicitOverrideKey(spriteId, facing, isMoving) {
    const candidates = [];
    if (isMoving && facing) {
      candidates.push(`${spriteId}_WALK_${facing}`);
    }
    if (isMoving) {
      candidates.push(`${spriteId}_WALK`);
    }
    if (facing) {
      candidates.push(`${spriteId}_${facing}`);
    }
    return candidates.find((key) => this.spritesById.has(key)) ?? null;
  }

  #resolveDirectionalGridFrame(definition, sheetImage, facing, isMoving, nowMs) {
    const grid = definition.directionalGrid;
    const frameWidth = definition.width || 16;
    const frameHeight = definition.height || 16;
    const originX = definition.x || 0;
    const originY = definition.y || 0;

    const directions = grid.directions || ["DOWN", "UP", "LEFT", "RIGHT"];
    const maxRows = Math.max(1, Math.floor((sheetImage.height - originY) / frameHeight));
    const rawRowIndex = facing ? directions.indexOf(facing) : 0;
    const rowIndex = rawRowIndex >= 0 ? Math.min(rawRowIndex, maxRows - 1) : 0;

    const maxCols = Math.max(1, Math.floor((sheetImage.width - originX) / frameWidth));
    const walkColumns = Math.min(grid.walkColumns || maxCols, maxCols);
    const idleColumn = Math.min(grid.idleColumn || 0, maxCols - 1);
    const frameDurationMs = grid.frameDurationMs || definition.frameDurationMs || 150;

    const columnIndex = (isMoving && walkColumns > 1)
        ? Math.floor(nowMs / frameDurationMs) % walkColumns
        : idleColumn;

    return {
      x: originX + columnIndex * frameWidth,
      y: originY + rowIndex * frameHeight,
      width: frameWidth,
      height: frameHeight
    };
  }

  #resolveFrameRect(definition, nowMs, sheetImage = null) {
    if (Array.isArray(definition.frames) && definition.frames.length > 0) {
      const durationMs = definition.frameDurationMs || 200;
      const frameIndex = Math.floor(nowMs / durationMs) % definition.frames.length;
      return definition.frames[frameIndex];
    }

    const originX = definition.x || 0;
    const originY = definition.y || 0;
    const width = definition.width;
    const height = definition.height;

    if (definition.frameDurationMs > 0 && sheetImage && width > 0) {
      const availableWidth = Math.max(width, sheetImage.naturalWidth - originX);
      const frameCount = Math.max(1, Math.floor(availableWidth / width));
      if (frameCount > 1) {
        const frameIndex = Math.floor(nowMs / definition.frameDurationMs) % frameCount;
        return {
          x: originX + frameIndex * width,
          y: originY,
          width,
          height,
        };
      }
    }

    return {x: originX, y: originY, width, height};
  }

}
