import {PresetPanel} from "./editor/presetPanel.js";
import {SpriteGridPanel} from "./editor/spriteGridPanel.js";

function ensureStylesheetLoaded() {
  if (document.getElementById("sprite-palette-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "sprite-palette-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("./editor/spritePalette.css", import.meta.url).href;
  document.head.appendChild(link);
}

export class SpritePaletteDrawer {
  constructor(spriteRegistry, editorState, presetStorage) {
    ensureStylesheetLoaded();

    this.container = document.createElement("aside");
    this.container.className = "sprite-palette-drawer";

    const presetPanel = new PresetPanel(spriteRegistry, editorState, presetStorage);
    const spriteGridPanel = new SpriteGridPanel(spriteRegistry, editorState);

    this.container.append(presetPanel.element, spriteGridPanel.element);
    document.body.appendChild(this.container);

    editorState.subscribe((state) => {
      this.container.classList.toggle("is-open", state.enabled);
    });
  }
}
