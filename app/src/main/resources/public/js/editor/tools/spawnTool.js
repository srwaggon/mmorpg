export class SpawnTool {
  constructor(editorState, {onSetTileSpawn}) {
    this.state = editorState;
    this.onSetTileSpawn = onSetTileSpawn;
  }

  onPointerDown(mouseEvent, {tileCoordinate}) {
    if (!tileCoordinate || !this.onSetTileSpawn) {
      return;
    }

    if (mouseEvent.button === 2) {
      this.onSetTileSpawn(tileCoordinate.tileX, tileCoordinate.tileY, null);
      return;
    }

    const {templateId, nameOverride} = this.state.spawnSelection;
    const trimmedTemplateId = (templateId || "").trim();
    if (!trimmedTemplateId) {
      return;
    }

    const trimmedName = (nameOverride || "").trim();
    this.onSetTileSpawn(tileCoordinate.tileX, tileCoordinate.tileY, {
      templateId: trimmedTemplateId,
      nameOverride: trimmedName || null,
    });
  }

  onSample(_mouseEvent, {currentMap, tileCoordinate}) {
    if (!currentMap || !tileCoordinate) {
      return;
    }
    const existingSpawn = (currentMap.spawns ?? []).find(
        (spawn) => spawn.tileX === tileCoordinate.tileX && spawn.tileY === tileCoordinate.tileY
    );
    this.state.sampleSpawnFromTile(existingSpawn);
  }
}
