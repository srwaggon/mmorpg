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
    isEnabled,
    isEditorActive,
    onAttack,
    onBlock = () => {},
    onMove,
    onPickupItem = () => {},
    onRangedAttack,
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

      if (mouseEvent.button !== 0) {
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
        const direction = this.#directionTowardWorldPoint(playerActor, worldX, worldY);
        this.facingDirection = direction;
        onAttack(direction);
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
    for (let index = groundItems.length - 1; index >= 0; index--) {
      const groundItem = groundItems[index];
      if (Math.hypot(worldX - groundItem.x, worldY - groundItem.y) <= 14) {
        return groundItem;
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
