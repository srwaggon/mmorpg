export class SpriteRegistry {
  constructor() {
    this.imagesBySheet = new Map();
    this.spritesById = new Map();
  }

  async loadManifest(manifestUrl = "assets/sprites.json") {
    const response = await fetch(manifestUrl);
    if (!response.ok) {
      console.warn(`Sprite manifest not found at ${manifestUrl}; using fallback rectangles.`);
      return;
    }

    const manifest = await response.json();
    const sheetEntries = Object.entries(manifest.sheets || {});

    await Promise.all(
      sheetEntries.map(([sheetName, imagePath]) => this.#loadSheetImage(sheetName, imagePath))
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
      sprites,
    }));
  }

  renderThumbnail(targetCanvas, spriteId) {
    const context = targetCanvas.getContext("2d");
    context.imageSmoothingEnabled = false;
    context.clearRect(0, 0, targetCanvas.width, targetCanvas.height);

    // Draw the base frame (bitmask 0, t = 0) scaled cleanly to the thumbnail canvas
    return this.draw(context, spriteId, 0, 0, targetCanvas.width, targetCanvas.height, {
      nowMs: 0,
      bitmask: 0,
    });
  }

  draw(context, spriteId, destinationX, destinationY, destinationWidth, destinationHeight,
       {nowMs = performance.now(), bitmask = 0} = {}) {
    const spriteDefinition = this.spritesById.get(spriteId);
    const sheetImage = spriteDefinition ? this.imagesBySheet.get(spriteDefinition.sheet) : null;
    if (!spriteDefinition || !sheetImage) {
      return false;
    }
    const frame = this.#resolveFrameRect(spriteDefinition, nowMs);

    const offsetColumn = spriteDefinition.autotile4Bit ? (bitmask % 4) : 0;
    const offsetRow = spriteDefinition.autotile4Bit ? Math.floor(bitmask / 4) : 0;

    const sourceX = frame.x + offsetColumn * frame.width;
    const sourceY = frame.y + offsetRow * frame.height;

    context.drawImage(
      sheetImage,
      sourceX,
      sourceY,
      frame.width,
      frame.height,
      Math.round(destinationX),
      Math.round(destinationY),
      destinationWidth,
      destinationHeight
    );
    return true;
  }

drawAnchored(context, spriteId, { facing, isMoving, nowMs, hitboxX, hitboxY, hitboxWidth, hitboxHeight, renderWidth, renderHeight, anchor }) {
    const drawWidth = (renderWidth && renderWidth > 0) ? renderWidth : hitboxWidth;
    const drawHeight = (renderHeight && renderHeight > 0) ? renderHeight : hitboxHeight;

    const drawX = hitboxX + (hitboxWidth - drawWidth) / 2;
    const drawY = anchor === "BOTTOM_CENTER"
                  ? (hitboxY + hitboxHeight) - drawHeight
                  : hitboxY + (hitboxHeight - drawHeight) / 2;

    const bounds = { x: drawX, y: drawY, width: drawWidth, height: drawHeight };

    const spriteDefinition = this.#resolveSpriteDefinition(spriteId, facing, isMoving);
    const sheetImage = spriteDefinition ? this.imagesBySheet.get(spriteDefinition.sheet) : null;
    if (!spriteDefinition || !sheetImage) {
      return { drewSprite: false, bounds };
    }

    const frame = this.#resolveFrameRect(spriteDefinition, nowMs || performance.now());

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

  #resolveSprite(spriteId, facing) {
    if (facing) {
      const directionalKey = `${spriteId}_${facing}`;
      const directionalSprite = this.spritesById.get(directionalKey);
      if (directionalSprite) {
        return directionalSprite;
      }
    }
    return this.spritesById.get(spriteId) || null;
  }

  #resolveSpriteDefinition(spriteId, facing, isMoving) {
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
    candidates.push(spriteId);

    for (const candidateKey of candidates) {
      const definition = this.spritesById.get(candidateKey);
      if (definition) {
        return definition;
      }
    }
    return null;
  }

  #resolveFrameRect(spriteDefinition, nowMs) {
    const frames = spriteDefinition.frames;
    if (!frames || frames.length === 0) {
      return spriteDefinition;
    }
    const frameDurationMs = spriteDefinition.frameDuration || 150;
    const frameIndex = Math.floor(nowMs / frameDurationMs) % frames.length;
    return frames[frameIndex];
  }



}
