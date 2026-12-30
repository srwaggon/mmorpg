import {
  createCheckbox,
  createInput,
  createRow,
  createTextarea,
  toInt,
  wrapField,
} from "../../ui/modalDom.js";
import {makeToggleSection} from "./sectionFactory.js";

export function createCollisionSection() {
  return makeToggleSection("Collision Box", false, (content) => {
    const offsetX = createInput("number", "-7");
    const offsetY = createInput("number", "-10");
    const width = createInput("number", "14");
    const height = createInput("number", "10");
    const blocksWalking = createCheckbox("Blocks Walking");
    const blocksProjectiles = createCheckbox("Blocks Projectiles");

    content.append(
        createRow([
          wrapField("Offset X", offsetX),
          wrapField("Offset Y", offsetY),
          wrapField("Width", width),
          wrapField("Height", height),
        ]),
        createRow([blocksWalking.label, blocksProjectiles.label])
    );

    return {
      extract: (def) => def.collisionProfile,
      populate(col) {
        offsetX.value = col?.offsetX ?? -7;
        offsetY.value = col?.offsetY ?? -10;
        width.value = col?.width ?? 14;
        height.value = col?.height ?? 10;
        blocksWalking.checked = col?.blocksWalking ?? true;
        blocksProjectiles.checked = col?.blocksProjectiles ?? false;
      },
      serialize: () => ({
        offsetX: toInt(offsetX.value, -7),
        offsetY: toInt(offsetY.value, -10),
        width: Math.max(1, toInt(width.value, 14)),
        height: Math.max(1, toInt(height.value, 10)),
        blocksWalking: blocksWalking.checked,
        blocksProjectiles: blocksProjectiles.checked,
      }),
    };
  });
}

export function createInteractionSection() {
  return makeToggleSection("Interactable", false, (content) => {
    const promptInput = createInput("text", "Interact");
    const requireFacing = createCheckbox("Require Facing Prop");

    content.append(
        createRow([
          wrapField("Prompt Label", promptInput),
          requireFacing.label,
        ])
    );

    return {
      extract: (def) => def.interactionProfile,
      populate(inter) {
        promptInput.value = inter?.promptLabel ?? "Interact";
        requireFacing.checked = inter?.requireFacing ?? true;
      },
      serialize: () => ({
        rangeMode: "ACTOR_REACH",
        extraReachMargin: 0,
        minRange: 0,
        maxRange: 0,
        requireFacing: requireFacing.checked,
        promptLabel: promptInput.value.trim() || "Interact",
      }),
    };
  });
}

export function createSignSection() {
  return makeToggleSection("Sign Text", true, (content) => {
    const linesInput = createTextarea("One line per message...");
    content.append(wrapField("Sign Lines", linesInput));

    return {
      extract: (def) => def.signProfile,
      populate(sign) {
        linesInput.value = (sign?.lines ?? []).join("\n");
      },
      serialize: () => ({
        lines: linesInput.value.split("\n").map((l) => l.trim()).filter(Boolean),
        showSpeechBubble: false,
      }),
    };
  });
}
