export class PropPromptRenderer {
  constructor(context, keybindStore = null) {
    this.context = context;
    this.keybindStore = keybindStore;
  }

  render(props, playerActor, hoveredPropId, isEditorEnabled) {
    if (isEditorEnabled || !Array.isArray(props) || !playerActor) {
      return;
    }

    const playerCenterX = playerActor.x + (playerActor.width ?? 0) / 2;
    const playerCenterY = playerActor.y + (playerActor.height ?? 0) / 2;
    const reachPx = (playerActor.meleeRange ?? 28) + 18;

    const target = this.#resolveTargetProp(props, playerCenterX, playerCenterY, reachPx, hoveredPropId);
    if (!target) {
      return;
    }

    const {prop, inRange} = target;
    const labelText = this.#buildPromptText(prop, inRange);
    this.#drawHighlight(prop, inRange);
    this.#drawPill(prop, labelText, inRange);
  }

  #resolveTargetProp(props, playerCenterX, playerCenterY, reachPx, hoveredPropId) {
    if (hoveredPropId) {
      const hovered = props.find((p) => p.id === hoveredPropId && p.promptLabel);
      if (hovered) {
        const dist = Math.hypot(hovered.x - playerCenterX, hovered.y - playerCenterY);
        return {prop: hovered, inRange: dist <= reachPx};
      }
    }

    let closest = null;
    let closestDist = reachPx;
    for (const prop of props) {
      if (!prop.promptLabel) {
        continue;
      }
      const dist = Math.hypot(prop.x - playerCenterX, prop.y - playerCenterY);
      if (dist <= closestDist) {
        closestDist = dist;
        closest = prop;
      }
    }

    return closest ? {prop: closest, inRange: true} : null;
  }

  #buildPromptText(prop, inRange) {
    const action = prop.promptLabel || "Interact";
    const name = prop.displayName ? ` ${prop.displayName}` : "";
    const keyLabel = this.keybindStore?.getPrimaryLabel("interact");
    const prefix = keyLabel ? `[${keyLabel}] ` : "";
    return inRange ? `${prefix}${action}${name}` : `${action}${name}`;
  }

  #drawHighlight(prop, inRange) {
    const {context} = this;
    const width = prop.renderWidth || 16;
    const height = prop.renderHeight || 16;
    const drawX = Math.round(prop.x - width / 2);
    const drawY = Math.round(
        prop.spriteAnchor === "BOTTOM_CENTER"
            ? prop.y - height
            : prop.spriteAnchor === "TOP_LEFT"
                ? prop.y
                : prop.y - height / 2
    );

    context.save();
    context.strokeStyle = inRange ? "rgba(250, 204, 21, 0.85)" : "rgba(148, 163, 184, 0.55)";
    context.lineWidth = 1.5;
    context.setLineDash([3, 2]);
    context.strokeRect(drawX - 1, drawY - 1, width + 2, height + 2);
    context.restore();
  }

  #drawPill(prop, text, inRange) {
    const {context} = this;
    const height = prop.renderHeight || 16;
    const topY = prop.spriteAnchor === "BOTTOM_CENTER"
        ? prop.y - height
        : prop.spriteAnchor === "TOP_LEFT"
            ? prop.y
            : prop.y - height / 2;

    context.save();
    context.font = "bold 10px monospace";
    const textWidth = context.measureText(text).width;
    const padX = 6;
    const pillWidth = Math.ceil(textWidth + padX * 2);
    const pillHeight = 16;
    const pillX = Math.round(prop.x - pillWidth / 2);
    const pillY = Math.round(topY - pillHeight - 5);

    context.fillStyle = "rgba(2, 6, 23, 0.88)";
    context.fillRect(pillX, pillY, pillWidth, pillHeight);

    context.strokeStyle = inRange ? "rgba(250, 204, 21, 0.8)" : "rgba(148, 163, 184, 0.45)";
    context.lineWidth = 1;
    context.strokeRect(pillX, pillY, pillWidth, pillHeight);

    context.fillStyle = inRange ? "#fef08a" : "#cbd5e1";
    context.textAlign = "center";
    context.textBaseline = "middle";
    context.fillText(text, prop.x, pillY + pillHeight / 2 + 0.5);
    context.restore();
  }
}
