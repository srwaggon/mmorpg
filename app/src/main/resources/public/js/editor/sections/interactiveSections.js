import {
  createCheckbox,
  createInput,
  createRow,
  createSelect,
  toInt,
  wrapField,
} from "../../ui/modalDom.js";
import {makeToggleSection} from "./sectionFactory.js";

export function createDoorSection() {
  return makeToggleSection("Door / Gate", true, (content) => {
    const openSpriteId = createInput("text", "e.g. wooden_door_open");
    const autoCloseMs = createInput("number", "Blank = stay open");
    const startsOpen = createCheckbox("Starts Open");
    const blocksWalkOpen = createCheckbox("Blocks Walk Open");
    const blocksProjOpen = createCheckbox("Blocks Proj Open");

    content.append(
        createRow([
          wrapField("Open Sprite ID", openSpriteId),
          wrapField("Auto-Close (ms)", autoCloseMs),
        ]),
        createRow([
          startsOpen.label,
          blocksWalkOpen.label,
          blocksProjOpen.label,
        ])
    );

    return {
      extract: (def) => def.doorProfile,
      populate(door) {
        openSpriteId.value = door?.openSpriteId ?? "";
        startsOpen.checked = door?.startsOpen ?? false;
        blocksWalkOpen.checked = door?.blocksWalkingWhenOpen ?? false;
        blocksProjOpen.checked = door?.blocksProjectilesWhenOpen ?? false;
        autoCloseMs.value = door?.autoCloseAfterMs ?? "";
      },
      validate() {
        if (!openSpriteId.value.trim()) {
          return "Open Sprite ID is required when Door / Gate is enabled.";
        }
        return null;
      },
      serialize: () => ({
        openSpriteId: openSpriteId.value.trim(),
        startsOpen: startsOpen.checked,
        blocksWalkingWhenOpen: blocksWalkOpen.checked,
        blocksProjectilesWhenOpen: blocksProjOpen.checked,
        autoCloseAfterMs: autoCloseMs.value.trim()
            ? Math.max(500, toInt(autoCloseMs.value, 5000))
            : null,
      }),
    };
  });
}

export function createShrineSection() {
  return makeToggleSection("Healing Shrine", true, (content) => {
    const healAmount = createInput("number", "0 = Full Heal");
    const cooldownMs = createInput("number", "15000");
    const cooldownSpriteId = createInput("text", "Optional recharging sprite");
    const activationMessage = createInput("text", "Optional blessing text");

    content.append(
        createRow([
          wrapField("Heal Amount (0 = Full)", healAmount),
          wrapField("Cooldown (ms)", cooldownMs),
        ]),
        createRow([
          wrapField("Cooldown Sprite ID", cooldownSpriteId),
          wrapField("Activation Message", activationMessage),
        ])
    );

    return {
      extract: (def) => def.shrineProfile,
      populate(shrine) {
        healAmount.value = shrine?.healAmount ?? 0;
        cooldownMs.value = shrine?.cooldownMs ?? 15000;
        cooldownSpriteId.value = shrine?.cooldownSpriteId ?? "";
        activationMessage.value = shrine?.activationMessage ?? "";
      },
      serialize: () => ({
        healAmount: Math.max(0, toInt(healAmount.value, 0)),
        cooldownMs: Math.max(0, toInt(cooldownMs.value, 15000)),
        cooldownSpriteId: cooldownSpriteId.value.trim() || null,
        activationMessage: activationMessage.value.trim() || null,
      }),
    };
  });
}

export function createTriggerSection() {
  return makeToggleSection("Trigger Zone / Trap", false, (content) => {
    const mode = createSelect(["ON_STEP", "PERIODIC_PULSE"]);
    const targetFilter = createSelect(["ANY_ACTOR", "HOSTILES_ONLY", "ALLIES_ONLY"]);
    const radiusPixels = createInput("number", "16");
    const armingDelayMs = createInput("number", "1000");
    const pulseIntervalMs = createInput("number", "1000");
    const maxTriggers = createInput("number", "1 (0 = unlimited)");
    const damageAmount = createInput("number", "0");
    const healAmount = createInput("number", "0");
    const messageInput = createInput("text", "Optional trigger message");
    const ignoreOwner = createCheckbox("Ignore Owner");
    const despawnWhenDepleted = createCheckbox("Despawn When Depleted");

    content.append(
        createRow([
          wrapField("Trigger Mode", mode),
          wrapField("Target Filter", targetFilter),
          wrapField("Radius (px)", radiusPixels),
        ]),
        createRow([
          wrapField("Arming Delay (ms)", armingDelayMs),
          wrapField("Pulse Interval (ms)", pulseIntervalMs),
          wrapField("Max Triggers (0 = ∞)", maxTriggers),
        ]),
        createRow([
          wrapField("Damage", damageAmount),
          wrapField("Heal", healAmount),
          wrapField("Message", messageInput),
        ]),
        createRow([ignoreOwner.label, despawnWhenDepleted.label])
    );

    return {
      extract: (def) => def.triggerProfile,
      populate(trig) {
        mode.value = trig?.mode ?? "ON_STEP";
        targetFilter.value = trig?.targetFilter ?? "ANY_ACTOR";
        radiusPixels.value = trig?.radiusPixels ?? 16;
        armingDelayMs.value = trig?.armingDelayMs ?? 1000;
        pulseIntervalMs.value = trig?.pulseIntervalMs ?? 1000;
        maxTriggers.value = trig?.maxTriggers ?? 1;
        damageAmount.value = trig?.damageAmount ?? 0;
        healAmount.value = trig?.healAmount ?? 0;
        messageInput.value = trig?.triggerMessage ?? "";
        ignoreOwner.checked = trig?.ignoreOwner ?? true;
        despawnWhenDepleted.checked = trig?.despawnWhenDepleted ?? true;
      },
      serialize: () => ({
        mode: mode.value,
        targetFilter: targetFilter.value,
        ignoreOwner: ignoreOwner.checked,
        radiusPixels: Math.max(1, toInt(radiusPixels.value, 16)),
        armingDelayMs: Math.max(0, toInt(armingDelayMs.value, 0)),
        pulseIntervalMs: Math.max(0, toInt(pulseIntervalMs.value, 1000)),
        maxTriggers: Math.max(0, toInt(maxTriggers.value, 1)),
        despawnWhenDepleted: despawnWhenDepleted.checked,
        damageAmount: Math.max(0, toInt(damageAmount.value, 0)),
        healAmount: Math.max(0, toInt(healAmount.value, 0)),
        triggerMessage: messageInput.value.trim() || null,
      }),
    };
  });
}

export function createLockSection() {
  return makeToggleSection("Key Lock", false, (content) => {
    const requiredItemId = createInput("text", "e.g. iron_key");
    const requiredTag = createInput("text", "e.g. dungeon_key");
    const lockedMessage = createInput("text", "Optional locked message");
    const consumeKey = createCheckbox("Consume Key");
    const relockOnRespawn = createCheckbox("Relock on Respawn");
    const ownerBypassesLock = createCheckbox("Owner Bypasses Lock");
    const allowPlayerRelock = createCheckbox("Allow Player Relock");
    const autoRelockOnClose = createCheckbox("Auto-Relock on Close");
    const canOwnerSetAutoRelock = createCheckbox("Owner Can Toggle Auto-Relock");

    content.append(
        createRow([
          wrapField("Required Item ID", requiredItemId),
          wrapField("Or Required Tag", requiredTag),
        ]),
        createRow([
          wrapField("Locked Message", lockedMessage),
        ]),
        createRow([consumeKey.label, relockOnRespawn.label]),
        createRow([ownerBypassesLock.label, allowPlayerRelock.label]),
        createRow([autoRelockOnClose.label, canOwnerSetAutoRelock.label]),
    );

    return {
      extract: (def) => def.lockProfile,
      populate(lock) {
        requiredItemId.value = lock?.requiredItemId ?? "";
        requiredTag.value = lock?.requiredTag ?? "";
        lockedMessage.value = lock?.lockedMessage ?? "";
        consumeKey.checked = lock?.consumeKey ?? true;
        relockOnRespawn.checked = lock?.relockOnRespawn ?? true;
        ownerBypassesLock.checked = lock?.ownerBypassesLock ?? false;
        allowPlayerRelock.checked = lock?.allowPlayerRelock ?? true;
        autoRelockOnClose.checked = lock?.autoRelockOnClose ?? false;
        canOwnerSetAutoRelock.checked = lock?.canOwnerSetAutoRelock ?? true;
      },
      validate() {
        if (!requiredItemId.value.trim() && !requiredTag.value.trim()) {
          return "Key Lock requires either a Required Item ID or a Required Tag.";
        }
        return null;
      },
      serialize: () => ({
        requiredItemId: requiredItemId.value.trim() || null,
        requiredTag: requiredTag.value.trim() || null,
        consumeKey: consumeKey.checked,
        relockOnRespawn: relockOnRespawn.checked,
        lockedMessage: lockedMessage.value.trim() || null,
        ownerBypassesLock: ownerBypassesLock.checked,
        allowPlayerRelock: allowPlayerRelock.checked,
        autoRelockOnClose: autoRelockOnClose.checked,
        canOwnerSetAutoRelock: canOwnerSetAutoRelock.checked,
      }),
    };
  });
}
