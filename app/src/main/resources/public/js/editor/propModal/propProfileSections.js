import {
  clampInt,
  createCheckbox,
  createInput,
  createRow,
  createSelect,
  createToggleGroup,
  toInt,
  wrapField,
} from "./propModalDom.js";

function makeToggleSection(titleText, isBehavior, buildFields) {
  const {group, toggle, content, sync} = createToggleGroup(titleText);
  const api = buildFields(content);
  return {
    element: group,
    isBehavior,
    isEnabled: () => toggle.checked,
    load(def) {
      const enabled = Boolean(api.extract(def));
      toggle.checked = enabled;
      api.populate(api.extract(def));
      sync();
    },
    validate() {
      return toggle.checked ? (api.validate?.() ?? null) : null;
    },
    serialize() {
      return toggle.checked ? api.serialize() : null;
    },
  };
}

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
    const linesInput = document.createElement("textarea");
    linesInput.className = "prop-modal-textarea";
    linesInput.placeholder = "One line per message...";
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

export function createHarvestableSection() {
  return makeToggleSection("Harvestable Resource", true, (content) => {
    const charges = createInput("number", "3");
    const toolMode = createSelect(["NONE", "OPTIONAL", "REQUIRED"]);
    const toolTag = createInput("text", "e.g. pickaxe");
    const itemId = createInput("text", "e.g. copper_ore");
    const minQty = createInput("number", "1");
    const maxQty = createInput("number", "2");
    const respawnMs = createInput("number", "15000");

    content.append(
        createRow([
          wrapField("Charges", charges),
          wrapField("Tool Mode", toolMode),
          wrapField("Tool Tag", toolTag),
        ]),
        createRow([
          wrapField("Yield Item ID", itemId),
          wrapField("Min Qty", minQty),
          wrapField("Max Qty", maxQty),
          wrapField("Respawn (ms)", respawnMs),
        ])
    );

    return {
      extract: (def) => def.harvestableProfile,
      populate(harv) {
        charges.value = harv?.maxCharges ?? 3;
        toolMode.value = harv?.toolRequirement?.mode ?? "NONE";
        toolTag.value = harv?.toolRequirement?.requiredTag ?? "";
        itemId.value = harv?.yields?.[0]?.itemId ?? "healing_salve";
        minQty.value = harv?.yields?.[0]?.minQuantity ?? 1;
        maxQty.value = harv?.yields?.[0]?.maxQuantity ?? 2;
        respawnMs.value = harv?.depletionProfile?.respawnDurationMs ?? 15000;
      },
      serialize: () => ({
        maxCharges: Math.max(1, toInt(charges.value, 3)),
        toolRequirement: {
          mode: toolMode.value,
          location: "EQUIPPED",
          requiredTag: toolTag.value.trim() || null,
          durabilityCost: toolMode.value === "NONE" ? 0 : 1,
          enhancementYieldMultiplier: 1.0,
        },
        yields: itemId.value.trim() ? [{
          itemId: itemId.value.trim(),
          minQuantity: Math.max(1, toInt(minQty.value, 1)),
          maxQuantity: Math.max(1, toInt(maxQty.value, 1)),
          dropChance: 1.0,
        }] : [],
        grantDirectlyToInventory: false,
        depletionProfile: {
          mode: "DISAPPEAR",
          blocksWalkingWhenDepleted: false,
          respawnDurationMs: Math.max(1000, toInt(respawnMs.value, 15000)),
        },
      }),
    };
  });
}

export function createDestructibleSection() {
  return makeToggleSection("Destructible Object", true, (content) => {
    const maxHp = createInput("number", "3");
    const dropItemId = createInput("text", "Optional drop item ID");
    const respawnMs = createInput("number", "Blank = permanent");

    content.append(
        createRow([
          wrapField("Max HP", maxHp),
          wrapField("Drop Item ID", dropItemId),
          wrapField("Respawn (ms)", respawnMs),
        ])
    );

    return {
      extract: (def) => def.destructibleProfile,
      populate(dest) {
        maxHp.value = dest?.maxHitPoints ?? 3;
        dropItemId.value = dest?.drops?.[0]?.itemId ?? "";
        respawnMs.value = dest?.depletionProfile?.respawnDurationMs ?? "";
      },
      serialize: () => ({
        maxHitPoints: Math.max(1, toInt(maxHp.value, 3)),
        toolRequirement: {
          mode: "NONE",
          location: "EQUIPPED",
          durabilityCost: 0,
          enhancementYieldMultiplier: 1.0,
        },
        drops: dropItemId.value.trim() ? [{
          itemId: dropItemId.value.trim(),
          minQuantity: 1,
          maxQuantity: 1,
          dropChance: 1.0,
        }] : [],
        depletionProfile: {
          mode: "DISAPPEAR",
          blocksWalkingWhenDepleted: false,
          respawnDurationMs: respawnMs.value.trim()
              ? Math.max(1000, toInt(respawnMs.value, 15000))
              : null,
        },
      }),
    };
  });
}

export function createContainerSection() {
  return makeToggleSection("Container Storage", true, (content) => {
    const capacity = createInput("number", "10");
    const allowDeposits = createCheckbox("Allow Player Deposits");

    content.append(
        createRow([
          wrapField("Slot Capacity", capacity),
          allowDeposits.label,
        ])
    );

    return {
      extract: (def) => def.containerProfile,
      populate(cont) {
        capacity.value = cont?.capacity ?? 10;
        allowDeposits.checked = cont?.allowDeposits ?? true;
      },
      serialize: () => ({
        capacity: clampInt(capacity.value, 10, 1, 40),
        allowDeposits: allowDeposits.checked,
        initialItems: [],
      }),
    };
  });
}

export function createStationSection() {
  return makeToggleSection("Crafting Station", true, (content) => {
    const stationType = createInput("text", "e.g. forge");
    const tier = createInput("number", "1");

    content.append(
        createRow([
          wrapField("Station Type", stationType),
          wrapField("Tier", tier),
        ])
    );

    return {
      extract: (def) => def.stationProfile,
      populate(stat) {
        stationType.value = stat?.stationType ?? "forge";
        tier.value = stat?.tier ?? 1;
      },
      serialize: () => ({
        stationType: stationType.value.trim() || "forge",
        tier: Math.max(1, toInt(tier.value, 1)),
      }),
    };
  });
}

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
