function lerp(start, end, factor) {
  return start + (end - start) * factor;
}

function interpolateEntities(olderList, newerList, factor) {
  return newerList.map(newerEntity => {
    const olderEntity = olderList.find(candidate => candidate.id === newerEntity.id);
    if (!olderEntity) {
      return { ...newerEntity, isMoving: newerEntity.isMoving ?? false };
    }

    const isMoving = newerEntity.isMoving !== undefined
        ? newerEntity.isMoving
        : (olderEntity.x !== newerEntity.x || olderEntity.y !== newerEntity.y);

    return {
      ...newerEntity,
      x: lerp(olderEntity.x, newerEntity.x, factor),
      y: lerp(olderEntity.y, newerEntity.y, factor),
      isMoving
    };
  });
}

export class SnapshotInterpolator {
  constructor(renderDelayMs = 100, maxBufferSize = 20) {
    this.renderDelayMs = renderDelayMs;
    this.maxBufferSize = maxBufferSize;
    this.buffer = [];
    this.enabled = true;
  }

  toggle() {
    this.enabled = !this.enabled;
  }

  push(actors, projectiles = [], timestamp = performance.now()) {
    this.buffer.push({timestamp, actors, projectiles});
    while (this.buffer.length > this.maxBufferSize) {
      this.buffer.shift();
    }
  }

  sample(now = performance.now()) {
    if (this.buffer.length === 0) {
      return {
        actors: [],
        projectiles: []
      };
    }

    const latest = this.buffer[this.buffer.length - 1];
    if (!this.enabled || this.buffer.length < 2) {
      return {
        actors: latest.actors,
        projectiles: latest.projectiles
      };
    }

    const renderTime = now - this.renderDelayMs;
    for (let i = this.buffer.length - 1; i >= 1; i--) {
      const older = this.buffer[i - 1];
      const newer = this.buffer[i];

      if (older.timestamp <= renderTime && renderTime <= newer.timestamp) {
        const span = newer.timestamp - older.timestamp;
        const factor = span > 0 ? (renderTime - older.timestamp) / span : 0;

        return {
          actors: interpolateEntities(older.actors, newer.actors, factor),
          projectiles: interpolateEntities(older.projectiles, newer.projectiles, factor)
        };
      }
    }

    return {
      actors: latest.actors,
      projectiles: latest.projectiles
    };
  }

  clear() {
    this.buffer = [];
  }

  seed(actors, projectiles = [], timestamp = performance.now()) {
    this.buffer = [
      { timestamp: timestamp - 50, actors, projectiles },
      { timestamp, actors, projectiles }
    ];
  }
}
