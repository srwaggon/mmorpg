import {isTypingInFormField} from "./domUtils.js";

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

const noop = () => {};

export class InputController {
  constructor(canvas, {
    keybindStore,
    isEnabled,
    isEditorActive,
    hasPendingTargetedCast = () => false,
    onConfirmTargetedCast = noop,
    onCancelTargetedCast = noop,
    onActionTriggered = noop,
    onAttack,
    onBlock = noop,
    onInteract = noop,
    onMove,
    onPickupItem = noop,
    onSelectTarget,
    onToggleHitboxes,
    screenToWorld,
    worldState,
  }) {
    this.keys = {};
    this.lastDx = 0;
    this.lastDy = 0;
    this.facingDirection = "DOWN";
    this.isBlocking = false;
    this.worldState = worldState;
    this.keybindStore = keybindStore;

    const releaseBlock = () => {
      if (!this.isBlocking) {
        return;
      }
      this.isBlocking = false;
      onBlock(false);
    };

    const clearMovementKeys = () => {
      this.keys = {};
      this.#emitMovement(onMove);
    };

    window.addEventListener("focusin", (event) => {
      if (isTypingInFormField(event)) {
        clearMovementKeys();
        releaseBlock();
      }
    });

    window.addEventListener("keydown", (keyboardEvent) => {
      if (!isEnabled() || isTypingInFormField(keyboardEvent)) {
        return;
      }

      if (keyboardEvent.code === "Escape" && hasPendingTargetedCast()) {
        onCancelTargetedCast();
        return;
      }

      const actions = this.keybindStore.getActionsForCode(keyboardEvent.code);
      if (!keyboardEvent.repeat) {
        for (const actionId of actions) {
          switch (actionId) {
            case "interact":
              onInteract(null);
              break;
            case "pickup_item":
              onPickupItem(null);
              break;
            case "toggle_interpolation":
              this.worldState.toggleInterpolation();
              break;
            case "toggle_hitboxes":
              onToggleHitboxes();
              break;
            case "attack":
              onAttack(this.facingDirection);
              break;
            default:
              onActionTriggered(actionId);
              break;
          }
        }
      }

      this.keys[keyboardEvent.code] = true;
      this.#emitMovement(onMove);
    });

    window.addEventListener("keyup", (keyboardEvent) => {
      if (!isEnabled() || isTypingInFormField(keyboardEvent)) {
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
        if (hasPendingTargetedCast()) {
          onCancelTargetedCast();
          return;
        }
        if (!this.isBlocking) {
          this.isBlocking = true;
          onBlock(true);
        }
        return;
      }

      const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);

      if (hasPendingTargetedCast()) {
        onConfirmTargetedCast(worldX, worldY);
        return;
      }

      const clickedProp = this.worldState.findPropAt(worldX, worldY);
      if (clickedProp) {
        onInteract(clickedProp.id);
        return;
      }

      const hitActor = this.worldState.findActorAt(worldX, worldY);
      if (hitActor) {
        onSelectTarget?.(hitActor.id);
        return;
      }

      const clickedGroundItem = this.worldState.findGroundItemAt(worldX, worldY);
      if (clickedGroundItem) {
        onPickupItem(clickedGroundItem.id);
        return;
      }

      const playerActor = this.worldState.getPlayerActor();
      if (playerActor?.targetActorId) {
        onSelectTarget?.(null);
      }

      if (playerActor) {
        onAttack(playerActor.facing ?? this.facingDirection);
      }
    });

    window.addEventListener("mouseup", (mouseEvent) => {
      if (mouseEvent.button === 2) {
        releaseBlock();
      }
    });

    window.addEventListener("blur", () => {
      clearMovementKeys();
      releaseBlock();
    });

    canvas.addEventListener("contextmenu", (mouseEvent) => {
      mouseEvent.preventDefault();
    });

    canvas.addEventListener("mousemove", (mouseEvent) => {
      if (!isEnabled() || isEditorActive()) {
        this.worldState.setHoveredPropId(null);
        canvas.style.cursor = "default";
        return;
      }
      if (hasPendingTargetedCast()) {
        canvas.style.cursor = "crosshair";
        return;
      }
      const {worldX, worldY} = screenToWorld(mouseEvent.offsetX, mouseEvent.offsetY);
      const hoveredProp = this.worldState.findPropAt(worldX, worldY);
      this.worldState.setHoveredPropId(hoveredProp?.id ?? null);
      canvas.style.cursor = hoveredProp?.promptLabel ? "pointer" : "default";
    });

    canvas.addEventListener("mouseleave", () => {
      this.worldState.setHoveredPropId(null);
      canvas.style.cursor = "default";
    });
  }

  #emitMovement(onMove) {
    let dx = 0;
    let dy = 0;
    if (this.keybindStore.isAnyKeyPressed("move_left", this.keys)) {
      dx -= 1;
    }
    if (this.keybindStore.isAnyKeyPressed("move_right", this.keys)) {
      dx += 1;
    }
    if (this.keybindStore.isAnyKeyPressed("move_up", this.keys)) {
      dy -= 1;
    }
    if (this.keybindStore.isAnyKeyPressed("move_down", this.keys)) {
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
