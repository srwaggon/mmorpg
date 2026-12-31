import {PropConfigPanel} from "./propConfigPanel.js";
import {SpawnConfigPanel} from "./spawnConfigPanel.js";
import {SpriteGridPanel} from "./spriteGridPanel.js";
import {TOOL_MODES} from "./tileBrush.js";
import {TileBrushPanel} from "./tileBrushPanel.js";
import {WarpConfigPanel} from "./warpConfigPanel.js";
import {createSegmentedControl} from "./segmentedControl.js";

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
  {value: TOOL_MODES.SPAWN, label: "Spawn", title: "Place or remove NPC/monster spawns"},
  {value: TOOL_MODES.PROP, label: "Prop", title: "Place or remove world props"}
];

export class SpritePaletteDrawer {
  constructor(
      spriteRegistry,
      editorState,
      presetStorage,
      {
        onCreatePropDefinition,
        onEditPropDefinition,
        onClonePropDefinition
      } = {}
  ) {
    ensureStylesheetLoaded();

    this.state = editorState;
    this.container = document.createElement("aside");
    this.container.className = "sprite-palette-drawer";

    const header = document.createElement("div");
    header.className = "sprite-palette-header";
    header.textContent = "MAP EDITOR [E]";

    const toolModeControl = createSegmentedControl({
      options: TOOL_MODE_OPTIONS,
      onSelect: (toolMode) => editorState.setToolMode(toolMode),
    });

    this.warpConfigPanel = new WarpConfigPanel(editorState);
    this.spawnConfigPanel = new SpawnConfigPanel(spriteRegistry, editorState);
    this.tileBrushPanel = new TileBrushPanel(spriteRegistry, editorState, presetStorage);
    this.spriteGridPanel = new SpriteGridPanel(spriteRegistry, editorState);
    this.propConfigPanel = new PropConfigPanel(spriteRegistry, editorState, {onCreateDefinition: onCreatePropDefinition, onEditDefinition: onEditPropDefinition, onCloneDefinition: onClonePropDefinition});

    this.container.append(
        header,
        toolModeControl.element,
        this.warpConfigPanel.element,
        this.spawnConfigPanel.element,
        this.propConfigPanel.element,
        this.tileBrushPanel.element,
        this.spriteGridPanel.element
    );

    const mountTarget = document.getElementById("rightDock") ?? document.body;
    mountTarget.appendChild(this.container);

    editorState.subscribe((state) => {
      this.container.classList.toggle("is-open", state.enabled);
      toolModeControl.setValue(state.toolMode);
    });
  }

  renderAnimations(nowMs) {
    if (!this.state.enabled) {
      return;
    }
    this.tileBrushPanel.renderAnimations(nowMs);
    this.spriteGridPanel.renderAnimations(nowMs);
    this.spawnConfigPanel.renderAnimations(nowMs);
    this.propConfigPanel.renderAnimations(nowMs);
  }

}
