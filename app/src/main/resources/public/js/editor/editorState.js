export const EDITOR_BRUSHES = [
  {id: "sprite", label: "Sprite", mode: "sprite"},
  {id: "foreground", label: "Foreground", mode: "foreground"},
  {id: "block", label: "Block", mode: "block"},
  {id: "nofly", label: "No-Fly", mode: "nofly"},
  {id: "warp", label: "Warp", mode: "warp"},
  {id: "preset", label: "Preset", mode: "preset"},
];

export class EditorState {
  constructor() {
    this.brushes = EDITOR_BRUSHES;
    this.enabled = false;
    this.selectedBrushIndex = 0;
    this.selectedSpriteId = "grass";
    this.selectedPresetId = null;
    this.activePreset = {
      name: "Custom",
      spriteId: "grass",
      foregroundSpriteId: null,
      blocksWalking: false,
      blocksFlying: false,
    };
    this.hoveredTile = null;
    this.listeners = new Set();
  }

  get activeBrush() {
    return this.brushes[this.selectedBrushIndex];
  }

  subscribe(listener) {
    this.listeners.add(listener);
    listener(this);
    return () => this.listeners.delete(listener);
  }

  #notify() {
    for (const listener of this.listeners) {
      listener(this);
    }
  }

  toggleEnabled() {
    this.enabled = !this.enabled;
    if (!this.enabled) {
      this.hoveredTile = null;
    }
    this.#notify();
  }

  selectBrushIndex(index) {
    if (index >= 0 && index < this.brushes.length && index !== this.selectedBrushIndex) {
      this.selectedBrushIndex = index;
      this.#notify();
    }
  }

  selectSprite(spriteId) {
    this.selectedSpriteId = spriteId;
    this.selectedPresetId = null;
    if (this.activeBrush.mode !== "foreground") {
      const spriteBrushIndex = this.brushes.findIndex((brush) => brush.mode === "sprite");
      if (spriteBrushIndex !== -1) {
        this.selectedBrushIndex = spriteBrushIndex;
      }
    }
    this.#notify();
  }

  selectForegroundSprite(spriteId) {
    this.selectedSpriteId = spriteId;
    this.selectedPresetId = null;
    const foregroundBrushIndex = this.brushes.findIndex((brush) => brush.mode === "foreground");
    if (foregroundBrushIndex !== -1) {
      this.selectedBrushIndex = foregroundBrushIndex;
    }
    this.#notify();
  }

  selectPreset(preset) {
    this.selectedSpriteId = preset.foregroundSpriteId || preset.spriteId;
    this.selectedPresetId = preset.id ?? null;
    this.activePreset = {
      name: preset.name || preset.foregroundSpriteId || preset.spriteId || "Preset",
      spriteId: preset.spriteId ?? null,
      foregroundSpriteId: preset.foregroundSpriteId ?? null,
      blocksWalking: Boolean(preset.blocksWalking),
      blocksFlying: Boolean(preset.blocksFlying),
    };
    const presetBrushIndex = this.brushes.findIndex((brush) => brush.mode === "preset");
    if (presetBrushIndex !== -1) {
      this.selectedBrushIndex = presetBrushIndex;
    }
    this.#notify();
  }

  setHoveredTile(hoveredTile) {
    this.hoveredTile = hoveredTile;
  }
}
