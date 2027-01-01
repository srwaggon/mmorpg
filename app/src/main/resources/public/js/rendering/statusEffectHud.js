export class StatusEffectHud {
  constructor(context, spriteRegistry) {
    this.context = context;
    this.sprites = spriteRegistry;
  }

  render(playerActor, targetActor, canvasWidth, nowMs) {
    if (playerActor?.statusEffects?.length > 0) {
      this.#renderEffectStrip(playerActor.statusEffects, 12, 12, nowMs);
    }
    if (targetActor && targetActor.id !== playerActor?.id && targetActor.statusEffects?.length > 0) {
      const stripWidth = targetActor.statusEffects.length * 30;
      const startX = Math.max(12, Math.round((canvasWidth - stripWidth) / 2));
      this.#renderEffectStrip(targetActor.statusEffects, startX, 12, nowMs);
    }
  }

  #renderEffectStrip(effects, startX, startY, nowMs) {
    const {context} = this;
    const boxSize = 26;
    const gap = 4;

    context.save();
    context.font = "9px monospace";
    context.textAlign = "center";

    effects.forEach((effect, index) => {
      const x = startX + index * (boxSize + gap);
      const y = startY;

      context.fillStyle = "rgba(15, 23, 42, 0.88)";
      context.fillRect(x, y, boxSize, boxSize);
      context.strokeStyle = "#38bdf8";
      context.lineWidth = 1;
      context.strokeRect(x, y, boxSize, boxSize);

      if (effect.iconSpriteId) {
        this.sprites.draw(context, effect.iconSpriteId, x + 2, y + 2, boxSize - 4, boxSize - 4, {nowMs});
      }

      if (effect.stacks > 1) {
        context.fillStyle = "#facc15";
        context.fillText(`x${effect.stacks}`, x + boxSize - 7, y + boxSize - 3);
      }

      const seconds = Math.max(0, effect.remainingMs / 1000).toFixed(0);
      context.fillStyle = "#e2e8f0";
      context.fillText(`${seconds}s`, x + boxSize / 2, y + boxSize + 9);
    });

    context.restore();
  }
}
