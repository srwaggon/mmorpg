import {buildTilePropertyPayload, hasPaintableEffect} from "../tileBrush.js";

export class PaintTool {
  constructor(editorState, {onSetTileProperties}) {
    this.state = editorState;
    this.onSetTileProperties = onSetTileProperties;
    this.isPainting = false;
    this.isEraseStroke = false;
    this.lastPaintedKey = null;
  }

  onPointerDown(mouseEvent, context) {
    this.isPainting = true;
    this.isEraseStroke = mouseEvent.button === 2;
    this.lastPaintedKey = null;
    this.onPointerMove(mouseEvent, context);
  }

  onPointerMove(_mouseEvent, {tileCoordinate}) {
    if (!tileCoordinate || !this.isPainting || !this.onSetTileProperties) {
      return;
    }

    const payload = buildTilePropertyPayload(this.state.brush, {
      isEraseStroke: this.isEraseStroke,
    });
    if (!hasPaintableEffect(payload)) {
      return;
    }

    const strokeKey = `${tileCoordinate.tileX},${tileCoordinate.tileY}:${JSON.stringify(payload)}`;
    if (strokeKey !== this.lastPaintedKey) {
      this.lastPaintedKey = strokeKey;
      this.onSetTileProperties(tileCoordinate.tileX, tileCoordinate.tileY, payload);
    }
  }

  onPointerUp() {
    this.isPainting = false;
    this.isEraseStroke = false;
    this.lastPaintedKey = null;
  }

  onSample(mouseEvent, {sampledTile}) {
    if (sampledTile) {
      this.state.sampleTile(sampledTile, !mouseEvent.shiftKey);
    }
  }
}
