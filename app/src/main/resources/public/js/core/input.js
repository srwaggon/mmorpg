function angleToCardinal(angleRadians) {
  if (angleRadians >= -Math.PI / 4 && angleRadians < Math.PI / 4) {
    return "RIGHT";
  }
  if (angleRadians >= Math.PI / 4 && angleRadians < (3 * Math.PI) / 4) {
    return "DOWN";
  }
  if (angleRadians >= (-3 * Math.PI) / 4 && angleRadians < -Math.PI / 4) {
    return "UP";
  }
  return "LEFT";
}

function findActorAtWorldPoint(actors, worldX, worldY) {
  if (!Array.isArray(actors)) {
    return null;
  }

  // Iterate backwards so overlapping actors favor the top-most rendered entry.
  for (let i = actors.length - 1; i >= 0; i -= 1) {
    const actor = actors[i];
    if (!actor) {
      continue;
    }
    const width = actor.width ?? 0;
    const height = actor.height ?? 0;
    if (
        worldX >= actor.x &&
        worldX <= actor.x + width &&
        worldY >= actor.y &&
        worldY <= actor.y + height
    ) {
      return actor;
    }
  }

  return null;
}

export class InputController {
  constructor(canvas, {
    getActors,
    getMyPlayer,
    getGroundItems,
    getProps,
    isEnabled,
    isEditorActive,
    onAttack,
    onBlock = () => {},
    onInteract = () => {},
    onMove,
    onPickupItem = () => {},
    onSelectTarget,
    onToggleHitboxes,
    onToggleInterpolation,
    screenToWorld,
  }) {
    this.keys = {};
    this.lastDx = 0;
    this.lastDy = 0;
    this.facingDirection = "DOWN";
    this.isBlocking = false;
    this.getGroundItems = getGroundItems;
    this.getProps = getProps;

    const releaseBlock = () => {
      if (!this.isBlocking) {
        return;
      }
      this.isBlocking = false;
      onBlock(false);
    };

    window.addEventListener("keydown", (keyboardEvent) => {
      if (!isEnabled()) {
        return;
      }

      if (keyboardEvent.code === "KeyF") {
        onInteract(null);
        onPickupItem(null);
        return;
      }

      if (keyboardEvent.code === "KeyI") {
        onToggleInterpolation();
        return;
      }

      if (keyboardEvent.code === "KeyH") {
        onToggleHitboxes();
        return;
      }

      if (keyboardEvent.code === "Space") {
        onAttack(this.facingDirection);
        return;
      }

      this.keys[keyboardEvent.code] = true;
      this.#emitMovement(onMove);
    });

    window.addEventListener("keyup", (keyboardEvent) => {
      if (!isEnabled()) {
        return;
      }

      this.keys[keyboardEvent.code] = false;
      this.#emitMovement(onMove);
    });

    canvas.addEventListener("mousedown", (mouseEvent) => {
      if (!isEnabled() || isEditorActive()) {
        return;
      }

      if (mouseEvent.button === 2) {
        if (!this.isBlocking) {
          this.isBlocking = true;
          onBlock(true);
        }
        return;
      }

      const clickedProp = this.#findPropAt(worldX, worldY);
      if (clickedProp) {
        onInteract(clickedProp.id);
        return;
      }

      const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);

      const hitActor = findActorAtWorldPoint(getActors?.(), worldX, worldY);
      if (hitActor) {
        onSelectTarget?.(hitActor.id);
        return;
      }

      const clickedGroundItem = this.#findGroundItemAt(worldX, worldY);
      if (clickedGroundItem) {
        onPickupItem(clickedGroundItem.id);
        return;
      }

      const playerActor = getMyPlayer();
      if (playerActor) {
        onAttack(playerActor.facing ?? this.facingDirection);
      }
    });

    window.addEventListener("mouseup", (mouseEvent) => {
      if (mouseEvent.button === 2) {
        releaseBlock();
      }
    });

    window.addEventListener("blur", releaseBlock);

    canvas.addEventListener("contextmenu", (mouseEvent) => {
      mouseEvent.preventDefault();
    });
  }

  #directionTowardWorldPoint(playerActor, worldX, worldY) {
    const centerX = playerActor.x + (playerActor.width ?? 0) / 2;
    const centerY = playerActor.y + (playerActor.height ?? 0) / 2;
    return angleToCardinal(Math.atan2(worldY - centerY, worldX - centerX));
  }

  #findGroundItemAt(worldX, worldY) {
    const groundItems = this.getGroundItems();
    for (let i = groundItems.length - 1; i >= 0; i--) {
      const groundItem = groundItems[i];
      if (Math.hypot(worldX - groundItem.x, worldY - groundItem.y) <= 14) {
        return groundItem;
      }
    }
    return null;
  }

  #findPropAt(worldX, worldY) {
    const props = this.getProps();
    if (!Array.isArray(props)) {
      return null;
    }

    // Iterate backwards so overlapping props favor the top-most rendered entry.
    for (let index = props.length - 1; index >= 0; index -= 1) {
      const prop = props[index];
      if (!prop) {
        continue;
      }

      const width = prop.renderWidth || 16;
      const height = prop.renderHeight || 16;
      const drawX = prop.x - width / 2;
      const drawY = prop.spriteAnchor === "BOTTOM_CENTER"
          ? prop.y - height
          : prop.spriteAnchor === "TOP_LEFT"
              ? prop.y
              : prop.y - height / 2;

      if (
          worldX >= drawX &&
          worldX <= drawX + width &&
          worldY >= drawY &&
          worldY <= drawY + height
      ) {
        return prop;
      }
    }

    return null;
  }


  #emitMovement(onMove) {
    let dx = 0;
    let dy = 0;
    if (this.keys["KeyA"] || this.keys["ArrowLeft"]) {
      dx -= 1;
    }
    if (this.keys["KeyD"] || this.keys["ArrowRight"]) {
      dx += 1;
    }
    if (this.keys["KeyW"] || this.keys["ArrowUp"]) {
      dy -= 1;
    }
    if (this.keys["KeyS"] || this.keys["ArrowDown"]) {
      dy += 1;
    }

    if (dx !== 0 || dy !== 0) {
      this.facingDirection = angleToCardinal(Math.atan2(dy, dx));
    }

    if (dx !== this.lastDx || dy !== this.lastDy) {
      this.lastDx = dx;
      this.lastDy = dy;
      onMove(dx, dy);
    }
  }
}
