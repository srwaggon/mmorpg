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

    const shouldSnap = Boolean(snapToGrid) && !mouseEvent.shiftKey;
    const tileSize = currentMap.tileSize || 16;
    const placeX = shouldSnap
        ? Math.floor(worldX / tileSize) * tileSize + tileSize / 2
        : Math.round(worldX);
    const placeY = shouldSnap
        ? (Math.floor(worldY / tileSize) + 1) * tileSize
        : Math.round(worldY);

    const trimmedCustomText = (customText || "").trim();
    this.onPlaceProp(trimmedDefinitionId, placeX, placeY, trimmedCustomText || null);
  }

  onSample(_mouseEvent, {worldX, worldY}) {
    this.state.samplePropFromWorld(this.worldState.findPropAt(worldX, worldY));
  }
}
