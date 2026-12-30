import {
  createInput,
  createRow,
  createSelect,
  toInt,
  wrapField,
} from "../../ui/modalDom.js";
import {makeToggleSection} from "./sectionFactory.js";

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
