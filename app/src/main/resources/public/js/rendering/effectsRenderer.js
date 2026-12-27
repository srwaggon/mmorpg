export class EffectsRenderer {
  constructor(context, spriteRegistry) {
    this.context = context;
    this.sprites = spriteRegistry;
  }

  renderProjectiles(projectiles, nowMs) {
    for (const projectile of projectiles) {
      this.sprites.drawAnchored(this.context, projectile.spriteId, {
        nowMs,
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

  renderSlashes(slashes, nowMs) {
    const {context} = this;
    for (const slash of slashes) {
      const alpha = Math.max(0, (slash.expiresAt - nowMs) / 140);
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

  renderFloatingTexts(floatingTexts) {
    const {context} = this;
    context.font = "bold 14px monospace";
    context.textAlign = "center";
    context.lineWidth = 4;
    context.lineJoin = "round";

    for (const floatingText of floatingTexts) {
      context.strokeStyle = "#2c2c2c";
      context.strokeText(floatingText.text, floatingText.x, floatingText.y);
      context.fillStyle = floatingText.color || "#ff8383";
      context.fillText(floatingText.text, floatingText.x, floatingText.y);
    }

    context.textAlign = "left";
  }
}
