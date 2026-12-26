const ITEM_DRAW_SIZE = 20;
const PICKUP_HINT_RADIUS_PX = 48;

export class GroundItemRenderer {
  constructor(context, spriteRegistry) {
    this.context = context;
    this.sprites = spriteRegistry;
  }

  render(groundItems, playerActor, nowMs) {
    if (!Array.isArray(groundItems) || groundItems.length === 0) {
      return;
    }

    const {context} = this;
    const playerCenterX = playerActor ? playerActor.x + playerActor.width / 2 : null;
    const playerCenterY = playerActor ? playerActor.y + playerActor.height / 2 : null;

    for (const groundItem of groundItems) {
      const bobOffsetY = Math.sin(nowMs / 240 + groundItem.x) * 1.5;
      const drawX = Math.round(groundItem.x - ITEM_DRAW_SIZE / 2);
      const drawY = Math.round(groundItem.y - ITEM_DRAW_SIZE / 2 + bobOffsetY);

      this.#drawGroundShadow(groundItem.x, groundItem.y);

      const drewSprite = groundItem.spriteId
          ? this.sprites.draw(
              context,
              groundItem.spriteId,
              drawX,
              drawY,
              ITEM_DRAW_SIZE,
              ITEM_DRAW_SIZE,
              {nowMs, isMoving: false}
          )
          : false;

      if (!drewSprite) {
        this.#drawFallbackLootBag(groundItem.x, groundItem.y + bobOffsetY);
      }

      if (groundItem.quantity > 1) {
        this.#drawQuantityBadge(drawX + ITEM_DRAW_SIZE, drawY + ITEM_DRAW_SIZE, groundItem.quantity);
      }

      if (playerCenterX !== null && playerCenterY !== null) {
        const distance = Math.hypot(playerCenterX - groundItem.x, playerCenterY - groundItem.y);
        if (distance <= PICKUP_HINT_RADIUS_PX) {
          this.#drawPickupLabel(groundItem.x, drawY - 6, groundItem.displayName, groundItem.quantity);
        }
      }
    }
  }

  renderSingle(groundItem, playerCenterX, playerCenterY, nowMs) {
    const {context} = this;
    const bobOffsetY = Math.sin(nowMs / 240 + groundItem.x) * 1.5;
    const drawX = Math.round(groundItem.x - ITEM_DRAW_SIZE / 2);
    const drawY = Math.round(groundItem.y - ITEM_DRAW_SIZE / 2 + bobOffsetY);

    this.#drawGroundShadow(groundItem.x, groundItem.y);

    const drewSprite = groundItem.spriteId
        ? this.sprites.draw(
            context,
            groundItem.spriteId,
            drawX,
            drawY,
            ITEM_DRAW_SIZE,
            ITEM_DRAW_SIZE,
            {nowMs, isMoving: false}
        )
        : false;

    if (!drewSprite) {
      this.#drawFallbackLootBag(groundItem.x, groundItem.y + bobOffsetY);
    }

    if (groundItem.quantity > 1) {
      this.#drawQuantityBadge(drawX + ITEM_DRAW_SIZE, drawY + ITEM_DRAW_SIZE, groundItem.quantity);
    }

    if (playerCenterX !== null && playerCenterY !== null) {
      const distance = Math.hypot(playerCenterX - groundItem.x, playerCenterY - groundItem.y);
      if (distance <= PICKUP_HINT_RADIUS_PX) {
        this.#drawPickupLabel(groundItem.x, drawY - 6, groundItem.displayName, groundItem.quantity);
      }
    }
  }


  #drawGroundShadow(centerX, centerY) {
    const {context} = this;
    context.save();
    context.beginPath();
    context.ellipse(centerX, centerY + 7, 8, 3.5, 0, 0, Math.PI * 2);
    context.fillStyle = "rgba(15, 23, 42, 0.45)";
    context.fill();
    context.strokeStyle = "rgba(250, 204, 21, 0.55)";
    context.lineWidth = 1;
    context.stroke();
    context.restore();
  }

  #drawFallbackLootBag(centerX, centerY) {
    const {context} = this;
    context.save();
    context.fillStyle = "#facc15";
    context.strokeStyle = "#422006";
    context.lineWidth = 1.5;
    context.beginPath();
    context.arc(centerX, centerY, 6, 0, Math.PI * 2);
    context.fill();
    context.stroke();
    context.restore();
  }

  #drawQuantityBadge(rightX, bottomY, quantity) {
    const {context} = this;
    context.save();
    context.font = "bold 10px monospace";
    context.textAlign = "right";
    context.textBaseline = "bottom";
    context.lineWidth = 3;
    context.strokeStyle = "#0f172a";
    const label = `${quantity}`;
    context.strokeText(label, rightX, bottomY);
    context.fillStyle = "#fef08a";
    context.fillText(label, rightX, bottomY);
    context.restore();
  }

  #drawPickupLabel(centerX, topY, displayName, quantity) {
    const {context} = this;
    const label = quantity > 1 ? `[F] ${displayName} (${quantity})` : `[F] ${displayName}`;
    context.save();
    context.font = "11px monospace";
    context.textAlign = "center";
    context.textBaseline = "bottom";
    context.lineWidth = 3.5;
    context.lineJoin = "round";
    context.strokeStyle = "#0f172a";
    context.strokeText(label, centerX, topY);
    context.fillStyle = "#fde047";
    context.fillText(label, centerX, topY);
    context.restore();
  }
}
