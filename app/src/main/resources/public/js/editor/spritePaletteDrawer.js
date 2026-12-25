import {TOOL_MODES} from "./tileBrush.js";
import {createSegmentedControl} from "./segmentedControl.js";
import {TileBrushPanel} from "./tileBrushPanel.js";
import {WarpConfigPanel} from "./warpConfigPanel.js";
import {SpriteGridPanel} from "./spriteGridPanel.js";

function ensureStylesheetLoaded() {
  if (document.getElementById("sprite-palette-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "sprite-palette-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("./spritePalette.css", import.meta.url).href;
  document.head.appendChild(link);
}

const TOOL_MODE_OPTIONS = [
  {value: TOOL_MODES.PAINT, label: "Paint", title: "Paint tile sprites and collision flags"},
  {value: TOOL_MODES.WARP, label: "Warp", title: "Place or clear tile warps"},
];

export class SpritePaletteDrawer {
  constructor(spriteRegistry, editorState, presetStorage) {
    ensureStylesheetLoaded();

    this.container = document.createElement("aside");
    this.container.className = "sprite-palette-drawer";

    const header = document.createElement("div");
    header.className = "sprite-palette-header";
    header.textContent = "MAP EDITOR [E]";

    const toolModeControl = createSegmentedControl({
      options: TOOL_MODE_OPTIONS,
      onSelect: (toolMode) => editorState.setToolMode(toolMode),
    });

    const warpConfigPanel = new WarpConfigPanel(editorState);
    const tileBrushPanel = new TileBrushPanel(spriteRegistry, editorState, presetStorage);
    const spriteGridPanel = new SpriteGridPanel(spriteRegistry, editorState);

    this.container.append(
        header,
        toolModeControl.element,
        warpConfigPanel.element,
        tileBrushPanel.element,
        spriteGridPanel.element
    );
    document.body.appendChild(this.container);

    editorState.subscribe((state) => {
      this.container.classList.toggle("is-open", state.enabled);
      toolModeControl.setValue(state.toolMode);
    });
  }
}
