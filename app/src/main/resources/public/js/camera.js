export class Camera {
  constructor(viewportWidth, viewportHeight) {
    this.viewportWidth = viewportWidth;
    this.viewportHeight = viewportHeight;
    this.x = 0;
    this.y = 0;
  }

  follow(targetActor, currentMap) {
    if (!targetActor || !currentMap) {
      this.x = 0;
      this.y = 0;
      return;
    }

    const mapWidthPixels = currentMap.tiles[0].length * currentMap.tileSize;
    const mapHeightPixels = currentMap.tiles.length * currentMap.tileSize;

    const desiredX = (targetActor.x + targetActor.width / 2) - this.viewportWidth / 2;
    const desiredY = (targetActor.y + targetActor.height / 2) - this.viewportHeight / 2;

    this.x = this.#clampAxis(desiredX, mapWidthPixels, this.viewportWidth);
    this.y = this.#clampAxis(desiredY, mapHeightPixels, this.viewportHeight);
  }

  screenToWorld(screenX, screenY) {
    return {
      worldX: screenX + this.x,
      worldY: screenY + this.y
    };
  }

  #clampAxis(desired, mapSize, viewportSize) {
    if (mapSize <= viewportSize) {
      return (mapSize - viewportSize) / 2;
    }
    return Math.max(0, Math.min(mapSize - viewportSize, desired));
  }
}
