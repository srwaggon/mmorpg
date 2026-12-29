import {resolvePropPlacementPoint} from "../propPlacement.js";

export class PropTool {
  constructor(editorState, {worldState, onPlaceProp, onRemoveProp}) {
    this.state = editorState;
    this.worldState = worldState;
    this.onPlaceProp = onPlaceProp;
    this.onRemoveProp = onRemoveProp;
  }

  onPointerDown(mouseEvent, {currentMap, worldX, worldY}) {
    if (!currentMap) {
      return;
    }

    if (mouseEvent.button === 2) {
      const clickedProp = this.worldState.findPropAt(worldX, worldY);
      if (clickedProp && this.onRemoveProp) {
        this.onRemoveProp(clickedProp.id);
      }
      return;
    }

    const {definitionId, customText, snapToGrid} = this.state.propSelection;
    const trimmedDefinitionId = (definitionId || "").trim();
    if (!trimmedDefinitionId || !this.onPlaceProp) {
      return;
    }

    const {x, y} = resolvePropPlacementPoint(currentMap, worldX, worldY, {
      snapToGrid,
      freeOverride: mouseEvent.shiftKey,
    });

    const trimmedCustomText = (customText || "").trim();
    this.onPlaceProp(trimmedDefinitionId, x, y, trimmedCustomText || null);
  }

  onSample(_mouseEvent, {worldX, worldY}) {
    this.state.samplePropFromWorld(this.worldState.findPropAt(worldX, worldY));
  }
}
