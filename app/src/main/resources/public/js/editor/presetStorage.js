import {COLLISION_RULES, LAYER_TARGETS, normalizeSavedBrush} from "./tileBrush.js";

const PRESETS_STORAGE_KEY = "mini_mmorpg_editor_tile_presets";

export class PresetStorage {
  loadAll() {
    try {
      const raw = localStorage.getItem(PRESETS_STORAGE_KEY);
      const parsed = raw ? JSON.parse(raw) : [];
      return Array.isArray(parsed) ? parsed.map(normalizeSavedBrush) : [];
    } catch {
      return [];
    }
  }

  saveAll(brushes) {
    localStorage.setItem(PRESETS_STORAGE_KEY, JSON.stringify(brushes));
  }

  add({name, brush}) {
    const brushes = this.loadAll();
    const fallbackName = brush.layerTarget === LAYER_TARGETS.NONE
        ? "Collision Brush"
        : brush.spriteId || "Brush";

    const createdBrush = {
      id: `brush-${Date.now()}`,
      name: (name || "").trim() || fallbackName,
      layerTarget: brush.layerTarget ?? LAYER_TARGETS.GROUND,
      spriteId: brush.spriteId || "grass",
      walkingRule: brush.walkingRule ?? COLLISION_RULES.UNCHANGED,
      flyingRule: brush.flyingRule ?? COLLISION_RULES.UNCHANGED,
    };

    brushes.push(createdBrush);
    this.saveAll(brushes);
    return {brushes, createdBrush};
  }

  remove(brushId) {
    const brushes = this.loadAll().filter((candidate) => candidate.id !== brushId);
    this.saveAll(brushes);
    return brushes;
  }
}
