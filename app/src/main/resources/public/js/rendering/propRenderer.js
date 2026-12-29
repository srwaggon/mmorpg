export class PropRenderer {
  constructor(context, spriteRegistry) {
    this.context = context;
    this.sprites = spriteRegistry;
  }

  renderSingle(prop, showHitboxes, nowMs) {
    const {context} = this;
    const {bounds} = this.sprites.drawAnchored(context, prop.spriteId, {
      nowMs,
      facing: "DOWN",
      isMoving: false,
      hitboxX: prop.x,
      hitboxY: prop.y,
      hitboxWidth: 0,
      hitboxHeight: 0,
      renderWidth: prop.renderWidth,
      renderHeight: prop.renderHeight,
      anchor: prop.spriteAnchor,
    });

    if (!this.sprites.spritesById.has(prop.spriteId)) {
      context.save();
      context.fillStyle = "rgba(34, 197, 94, 0.45)";
      context.strokeStyle = "#15803d";
      context.lineWidth = 1.5;
      context.fillRect(Math.round(bounds.x), Math.round(bounds.y), bounds.width, bounds.height);
      context.strokeRect(Math.round(bounds.x), Math.round(bounds.y), bounds.width, bounds.height);
      context.restore();
    }

    if (showHitboxes && prop.collisionBox) {
      const {x, y, width, height} = prop.collisionBox;
      context.save();
      context.strokeStyle = "#f59e0b";
      context.lineWidth = 1;
      context.strokeRect(x, y, width, height);
      context.restore();
    }
  }

  renderGhostPreview(definition, x, y, nowMs = performance.now()) {
    if (!definition) {
      return;
    }

    const {context} = this;
    context.save();
    context.globalAlpha = 0.6;

    const previewProp = {
      spriteId: definition.spriteId,
      x,
      y,
      renderWidth: definition.renderWidth,
      renderHeight: definition.renderHeight,
      spriteAnchor: definition.anchor ?? "BOTTOM_CENTER",
      collisionBox: definition.collisionProfile
          ? {
            x: x + definition.collisionProfile.offsetX,
            y: y + definition.collisionProfile.offsetY,
            width: definition.collisionProfile.width,
            height: definition.collisionProfile.height,
          }
          : null,
    };

    this.renderSingle(previewProp, true, nowMs);

    // Draw anchor crosshair at (x, y)
    context.globalAlpha = 0.9;
    context.strokeStyle = "#facc15";
    context.lineWidth = 1;
    context.beginPath();
    context.moveTo(x - 3, y);
    context.lineTo(x + 3, y);
    context.moveTo(x, y - 3);
    context.lineTo(x, y + 3);
    context.stroke();

    context.restore();
  }
}
