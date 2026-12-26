export class ActorRenderer {
  constructor(context, spriteRegistry) {
    this.context = context;
    this.sprites = spriteRegistry;
  }

  render(actors, playerActorId, targetActorId, showHitboxes, nowMs) {
    const {context} = this;
    const actorBoundsById = new Map();

    context.font = "11px monospace";
    context.textAlign = "center";

    const sortedActors = [...actors].sort(
        (first, second) => (first.y + first.height) - (second.y + second.height)
    );

    for (const actor of sortedActors) {
      const footBounds = this.#computeFootBounds(actor);

      if (actor.id === targetActorId) {
        const ringColor = this.#resolveTargetColor(actor, playerActorId);
        this.#drawTargetRing(footBounds, ringColor);
      }

      const {drewSprite, bounds} = this.sprites.drawAnchored(context, actor.spriteId, {
        nowMs,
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
        if (actor.id === playerActorId) {
          context.strokeStyle = "#ffffff";
          context.lineWidth = 2;
          context.strokeRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
      }

      this.#drawHealthBar(bounds.x, bounds.y, bounds.width, actor.hitPoints, actor.hitPointsMaximum);
      this.#drawName(actor.factions, actor.name, actor.x, bounds.y);

      if (showHitboxes) {
        context.strokeStyle = "#38bdf8";
        context.lineWidth = 1;
        context.strokeRect(actor.x, actor.y, actor.width, actor.height);
      }
    }

    context.textAlign = "left";
    return actorBoundsById;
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

    const {drewSprite, bounds} = this.sprites.drawAnchored(context, actor.spriteId, {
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
    actorBoundsById.set(actor.id, bounds);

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

    this.#drawHealthBar(bounds.x, bounds.y, bounds.width, actor.hitPoints, actor.hitPointsMaximum);
    this.#drawName(actor.factions, actor.name, actor.x, bounds.y);

    if (showHitboxes) {
      context.strokeStyle = "#38bdf8";
      context.lineWidth = 1;
      context.strokeRect(actor.x, actor.y, actor.width, actor.height);
    }

    context.restore();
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

    const [offsetX, offsetY] = offsets[actor.facing] || [0,0];
    context.fillStyle = "#ffffff";
    context.fillRect(centerX + offsetX - 3, centerY + offsetY - 3, 6, 6);
  }
}
