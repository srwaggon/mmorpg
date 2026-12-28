export class ActorRenderer {
  constructor(context, spriteRegistry) {
    this.context = context;
    this.sprites = spriteRegistry;
  }

  renderSingle(actor, playerActorId, targetActorId, showHitboxes, nowMs, actorBoundsById) {
    const {context} = this;
    context.save();
    context.font = "11px monospace";
    context.textAlign = "center";

    const footBounds = this.#computeFootBounds(actor);

    if (actor.id === targetActorId) {
      const ringColor = this.#resolveTargetColor(actor, playerActorId);
      this.#drawTargetRing(footBounds, ringColor);
    }

    const bounds = this.#computeSpriteBounds(actor);
    actorBoundsById.set(actor.id, bounds);

    if (actor.facing === "UP") {
      this.#drawShieldIndicator(actor, bounds, nowMs);
    }

    const {drewSprite} = this.sprites.drawAnchored(context, actor.spriteId, {
      nowMs,
      facing: actor.facing,
      isMoving: actor.isMoving,
      hitboxX: actor.x,
      hitboxY: actor.y,
      hitboxWidth: actor.width,
      hitboxHeight: actor.height,
      renderWidth: actor.renderWidth,
      renderHeight: actor.renderHeight,
      anchor: actor.anchor,
    });

    if (!drewSprite) {
      context.fillStyle = actor.color;
      context.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
      this.#drawFacingIndicator(actor, bounds);
      if (actor.id === playerActorId) {
        context.strokeStyle = "#ffffff";
        context.lineWidth = 2;
        context.strokeRect(bounds.x, bounds.y, bounds.width, bounds.height);
      }
    }

    if (actor.facing !== "UP") {
      this.#drawShieldIndicator(actor, bounds, nowMs);
    }

    this.#drawHealthBar(bounds.x, bounds.y, bounds.width, actor.hitPoints, actor.hitPointsMaximum);
    this.#drawName(actor.factions, actor.name, actor.x, bounds.y);

    if (showHitboxes) {
      context.strokeStyle = "#38bdf8";
      context.lineWidth = 1;
      context.strokeRect(actor.x, actor.y, actor.width, actor.height);
    }

    context.restore();
  }

  #computeSpriteBounds(actor) {
    const drawWidth = (actor.renderWidth && actor.renderWidth > 0) ? actor.renderWidth
        : actor.width;
    const drawHeight = (actor.renderHeight && actor.renderHeight > 0) ? actor.renderHeight
        : actor.height;
    const drawX = actor.x + (actor.width - drawWidth) / 2;
    const drawY = actor.anchor === "BOTTOM_CENTER"
        ? (actor.y + actor.height) - drawHeight
        : actor.y + (actor.height - drawHeight) / 2;
    return {x: drawX, y: drawY, width: drawWidth, height: drawHeight};
  }

  #computeFootBounds(actor) {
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

  #computeShieldBounds(actor, actorBounds) {
    const directionalOffsets = {
      DOWN:  {xFactor: 0,       yFactor: 0.125},
      UP:    {xFactor: 0,       yFactor: -0.1875},
      LEFT:  {xFactor: -0.375,  yFactor: 0.0625},
      RIGHT: {xFactor: 0.375,   yFactor: 0.0625},
    };

    const offset = directionalOffsets[actor.facing] ?? {xFactor: 0, yFactor: 0};
    return {
      x: Math.round(actorBounds.x + actorBounds.width * offset.xFactor),
      y: Math.round(actorBounds.y + actorBounds.height * offset.yFactor),
      width: actorBounds.width,
      height: actorBounds.height,
    };
  }

  #drawShieldIndicator(actor, bounds, nowMs) {
    if (!actor.isBlocking) {
      return;
    }

    const shieldBounds = this.#computeShieldBounds(actor, bounds);
    const drewSprite = actor.shieldSpriteId
        ? this.sprites.draw(
            this.context,
            actor.shieldSpriteId,
            shieldBounds.x,
            shieldBounds.y,
            shieldBounds.width,
            shieldBounds.height,
            {nowMs, facing: actor.facing, isMoving: actor.isMoving}
        )
        : false;


    if (drewSprite) {
      return;
    }

    const {context} = this;
    const centerX = bounds.x + bounds.width / 2;
    const centerY = bounds.y + bounds.height / 2;

    const bars = {
      RIGHT: [bounds.x + bounds.width + 1, centerY - 8, 4, 16],
      LEFT: [bounds.x - 5, centerY - 8, 4, 16],
      DOWN: [centerX - 8, bounds.y + bounds.height + 1, 16, 4],
      UP: [centerX - 8, bounds.y - 5, 16, 4]
    };

    const rect = bars[actor.facing];
    if (!rect) {
      return;
    }

    context.save();
    context.fillStyle = "#fbbf24";
    context.strokeStyle = "#78350f";
    context.lineWidth = 1.5;
    context.fillRect(...rect);
    context.strokeRect(...rect);
    context.restore();
  }

  #drawHealthBar(x, y, width, hitPoints, hitPointsMaximum) {
    const {context} = this;
    const percent = Math.max(0, hitPoints / hitPointsMaximum);
    context.fillStyle = "#ffffff";
    context.fillRect(x - 1, y - 11, width + 2, 7);
    context.fillStyle = "#450a0a";
    context.fillRect(x, y - 10, width, 5);
    context.fillStyle = "#22c55e";
    context.fillRect(x, y - 10, width * percent, 5);
  }

  #drawName(factions, name, x, y) {
    const {context} = this;
    context.lineWidth = 4;
    context.lineJoin = "round";
    context.strokeStyle = "#2c2c2c";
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
}
