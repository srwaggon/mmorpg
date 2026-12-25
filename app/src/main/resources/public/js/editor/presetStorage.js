const PRESETS_STORAGE_KEY = "mini_mmorpg_editor_tile_presets";

export class PresetStorage {
  loadAll() {
    try {
      const raw = localStorage.getItem(PRESETS_STORAGE_KEY);
      const parsed = raw ? JSON.parse(raw) : [];
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }

  saveAll(presets) {
    localStorage.setItem(PRESETS_STORAGE_KEY, JSON.stringify(presets));
  }

  add({name, spriteId = null, foregroundSpriteId = null, blocksWalking = false, blocksFlying = false}) {
    const presets = this.loadAll();
    const fallbackName = foregroundSpriteId || spriteId || "Preset";
    const createdPreset = {
      id: `preset-${Date.now()}`,
      name: (name || "").trim() || fallbackName,
      spriteId: spriteId || null,
      foregroundSpriteId: foregroundSpriteId || null,
      blocksWalking: Boolean(blocksWalking),
      blocksFlying: Boolean(blocksFlying),
    };
    presets.push(createdPreset);
    this.saveAll(presets);
    return {presets, createdPreset};
  }

  remove(presetId) {
    const presets = this.loadAll().filter((candidate) => candidate.id !== presetId);
    this.saveAll(presets);
    return presets;
  }
}
