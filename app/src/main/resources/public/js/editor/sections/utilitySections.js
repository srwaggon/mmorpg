import {
  clampInt,
  createCheckbox,
  createInput,
  createRow,
  toInt,
  wrapField,
} from "../../ui/modalDom.js";
import {makeToggleSection} from "./sectionFactory.js";

export function createContainerSection() {
  return makeToggleSection("Container Storage", true, (content) => {
    const capacity = createInput("number", "10");
    const allowDeposits = createCheckbox("Allow Player Deposits");
    let savedInitialItems = [];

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
        savedInitialItems = Array.isArray(cont?.initialItems) ? cont?.initialItems : [];
      },
      serialize: () => ({
        capacity: clampInt(capacity.value, 10, 1, 40),
        allowDeposits: allowDeposits.checked,
        initialItems: savedInitialItems,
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
