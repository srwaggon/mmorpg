const STORAGE_KEY = "mini_mmorpg_keybinds_v2";

export const ACTION_CATALOG = [
  {id: "move_up", label: "Move Up", category: "Movement"},
  {id: "move_down", label: "Move Down", category: "Movement"},
  {id: "move_left", label: "Move Left", category: "Movement"},
  {id: "move_right", label: "Move Right", category: "Movement"},
  {id: "attack", label: "Primary Attack", category: "Combat"},
  {id: "interact", label: "Interact", category: "World"},
  {id: "pickup_item", label: "Pick Up Item", category: "World"},
  {id: "toggle_inventory", label: "Inventory & Gear", category: "Interface"},
  {id: "toggle_abilities", label: "Abilities & Spells", category: "Interface"},
  {id: "toggle_editor", label: "Toggle Map Editor", category: "Editor"},
  {id: "toggle_interpolation", label: "Toggle Interpolation", category: "Debug"},
  {id: "toggle_hitboxes", label: "Toggle Hitboxes", category: "Debug"},
  {id: "hotbar_0", label: "Action Bar Slot 1", category: "Action Bar"},
  {id: "hotbar_1", label: "Action Bar Slot 2", category: "Action Bar"},
  {id: "hotbar_2", label: "Action Bar Slot 3", category: "Action Bar"},
  {id: "hotbar_3", label: "Action Bar Slot 4", category: "Action Bar"},
  {id: "hotbar_4", label: "Action Bar Slot 5", category: "Action Bar"},
  {id: "hotbar_5", label: "Action Bar Slot 6", category: "Action Bar"},
  {id: "hotbar_6", label: "Action Bar Slot 7", category: "Action Bar"},
  {id: "hotbar_7", label: "Action Bar Slot 8", category: "Action Bar"},
  {id: "hotbar_8", label: "Action Bar Slot 9", category: "Action Bar"},
  {id: "hotbar_9", label: "Action Bar Slot 10", category: "Action Bar"},
];

const DEFAULT_BINDINGS = {
  move_up: ["KeyW", "ArrowUp"],
  move_down: ["KeyS", "ArrowDown"],
  move_left: ["KeyA", "ArrowLeft"],
  move_right: ["KeyD", "ArrowRight"],
  attack: ["Space"],
  interact: ["KeyF"],
  pickup_item: ["KeyF"],
  toggle_inventory: ["KeyB"],
  toggle_abilities: ["KeyK"],
  toggle_editor: ["KeyE"],
  toggle_interpolation: ["KeyI"],
  toggle_hitboxes: ["KeyH"],
  hotbar_0: ["Digit1"],
  hotbar_1: ["Digit2"],
  hotbar_2: ["Digit3"],
  hotbar_3: ["Digit4"],
  hotbar_4: ["Digit5"],
  hotbar_5: ["Digit6"],
  hotbar_6: ["Digit7"],
  hotbar_7: ["Digit8"],
  hotbar_8: ["Digit9"],
  hotbar_9: ["Digit0"],
};

export function formatKeyCodeLabel(code) {
  if (!code) return "";
  if (code.startsWith("Digit")) return code.slice(5);
  if (code.startsWith("Key")) return code.slice(3);
  if (code.startsWith("Arrow")) return code.slice(5);
  if (code === "Space") return "SPACE";
  return code;
}

export class KeybindStore {
  constructor() {
    this.bindings = this.#buildInitialBindings();
    this.listeners = new Set();
  }

  getKeysForAction(actionId) {
    return [...(this.bindings[actionId] ?? [])];
  }

  getPrimaryLabel(actionId) {
    const keys = this.bindings[actionId] ?? [];
    return keys.length > 0 ? formatKeyCodeLabel(keys[0]) : "";
  }

  getActionsForCode(code) {
    const matched = [];
    for (const [actionId, codes] of Object.entries(this.bindings)) {
      if (Array.isArray(codes) && codes.includes(code)) {
        matched.push(actionId);
      }
    }
    return matched;
  }

  isAnyKeyPressed(actionId, pressedKeysMap) {
    const codes = this.bindings[actionId] ?? [];
    return codes.some((code) => Boolean(pressedKeysMap[code]));
  }

  getConflictingCodes() {
    const usageCount = new Map();
    for (const codes of Object.values(this.bindings)) {
      for (const code of codes ?? []) {
        usageCount.set(code, (usageCount.get(code) ?? 0) + 1);
      }
    }
    const conflicts = new Set();
    for (const [code, count] of usageCount.entries()) {
      if (count > 1) {
        conflicts.add(code);
      }
    }
    return conflicts;
  }

  addKey(actionId, code) {
    if (!code) return;
    const current = this.bindings[actionId] ?? [];
    if (!current.includes(code)) {
      this.bindings[actionId] = [...current, code];
      this.#save();
      this.#notify();
    }
  }

  removeKey(actionId, code) {
    const current = this.bindings[actionId] ?? [];
    this.bindings[actionId] = current.filter((existing) => existing !== code);
    this.#save();
    this.#notify();
  }

  resetDefaults() {
    this.bindings = this.#cloneDefaults();
    this.#save();
    this.#notify();
  }

  subscribe(listener) {
    this.listeners.add(listener);
    return () => this.listeners.delete(listener);
  }

  #notify() {
    for (const listener of this.listeners) {
      listener(this.bindings);
    }
  }

  #cloneDefaults() {
    const clone = {};
    for (const [actionId, codes] of Object.entries(DEFAULT_BINDINGS)) {
      clone[actionId] = [...codes];
    }
    return clone;
  }

  #buildInitialBindings() {
    const base = this.#cloneDefaults();
    const saved = this.#load();
    for (const [actionId, codes] of Object.entries(saved)) {
      if (Array.isArray(codes)) {
        base[actionId] = codes.filter((code) => typeof code === "string");
      }
    }
    return base;
  }

  #load() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : {};
    } catch {
      return {};
    }
  }

  #save() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.bindings));
    } catch {
      // Ignore storage errors
    }
  }
}
