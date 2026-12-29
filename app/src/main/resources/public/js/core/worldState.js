import {EffectManager} from "./effects.js";
import {SnapshotInterpolator} from "./interpolator.js";
import {SpeechBubbleStore} from "../chat/speechBubbles.js";

export class WorldState {
  constructor() {
    this.playerActorId = null;
    this.currentMap = null;
    this.pendingMap = null;
    this.groundItems = [];
    this.props = [];

    this.interpolator = new SnapshotInterpolator();
    this.effects = new EffectManager();
    this.speechBubbles = new SpeechBubbleStore();

    this.hoveredPropId = null;
  }

  get isJoined() {
    return this.playerActorId !== null;
  }

  setPlayerActorId(actorId) {
    this.playerActorId = actorId;
  }

  ingestChatMessage(message) {
    this.speechBubbles.upsertFromChatPacket(message);
  }

  ingestMapData(mapData) {
    this.hoveredPropId = null;
    if (!this.currentMap) {
      this.currentMap = mapData;
      this.groundItems = [];
      this.props = [];
      this.interpolator.clear();
    } else {
      this.pendingMap = mapData;
    }
  }

  ingestState(stateMessage, nowMs = performance.now()) {
    if (this.pendingMap && stateMessage.mapId !== this.pendingMap.mapId) {
      return;
    }

    const incomingActors = stateMessage.actors || [];
    const incomingProjectiles = stateMessage.projectiles || [];
    this.groundItems = stateMessage.groundItems || [];
    this.props = Array.isArray(stateMessage.props) ? stateMessage.props : [];

    if (this.pendingMap && stateMessage.mapId === this.pendingMap.mapId) {
      this.currentMap = this.pendingMap;
      this.pendingMap = null;
      this.effects.clear();
      this.interpolator.seed(incomingActors, incomingProjectiles, nowMs);
    } else {
      this.interpolator.push(incomingActors, incomingProjectiles, nowMs);
    }

    const incomingEvents = stateMessage.events || [];
    for (const gameEvent of incomingEvents) {
      if (
          gameEvent.kind === "TILE_UPDATED" &&
          this.currentMap &&
          this.currentMap.mapId === gameEvent.mapId
      ) {
        this.currentMap.tiles[gameEvent.tileY][gameEvent.tileX] = gameEvent.tile;
      }

      if (
          gameEvent.kind === "MAP_SPAWNS_UPDATED" &&
          this.currentMap &&
          this.currentMap.mapId === this.currentMap.mapId
      ) {
        this.currentMap.spawns = gameEvent.spawns;
      }
    }

    this.effects.ingest(incomingEvents, nowMs);
  }

  sampleFrame(nowMs = performance.now()) {
    this.effects.update(nowMs);
    const {actors, projectiles} = this.interpolator.sample(nowMs);
    const playerActor = actors.find((actor) => actor.id === this.playerActorId) ?? null;

    return {
      actors,
      projectiles,
      playerActor,
      targetActorId: playerActor?.targetActorId ?? null,
    };
  }

  getSampledActors() {
    return this.interpolator.sample().actors;
  }

  getPlayerActor() {
    return this.getSampledActors().find((actor) => actor.id === this.playerActorId) ?? null;
  }

  toggleInterpolation() {
    this.interpolator.toggle();
  }

  findActorAt(worldX, worldY) {
    const actors = this.getSampledActors();
    for (let index = actors.length - 1; index >= 0; index -= 1) {
      const actor = actors[index];
      if (!actor) {
        continue;
      }
      const width = actor.width ?? 0;
      const height = actor.height ?? 0;
      if (
          worldX >= actor.x &&
          worldX <= actor.x + width &&
          worldY >= actor.y &&
          worldY <= actor.y + height
      ) {
        return actor;
      }
    }
    return null;
  }

  findGroundItemAt(worldX, worldY, radius = 14) {
    for (let index = this.groundItems.length - 1; index >= 0; index -= 1) {
      const groundItem = this.groundItems[index];
      if (groundItem && Math.hypot(worldX - groundItem.x, worldY - groundItem.y) <= radius) {
        return groundItem;
      }
    }
    return null;
  }

  findPropAt(worldX, worldY) {
    if (!Array.isArray(this.props)) {
      return null;
    }

    const sortedByDepth = [...this.props].sort((first, second) => first.y - second.y);
    for (let index = sortedByDepth.length - 1; index >= 0; index -= 1) {
      const prop = sortedByDepth[index];
      if (!prop) {
        continue;
      }

      const width = prop.renderWidth || 16;
      const height = prop.renderHeight || 16;
      const drawX = prop.x - width / 2;
      const drawY = prop.spriteAnchor === "BOTTOM_CENTER"
          ? prop.y - height
          : prop.spriteAnchor === "TOP_LEFT"
              ? prop.y
              : prop.y - height / 2;

      if (
          worldX >= drawX &&
          worldX <= drawX + width &&
          worldY >= drawY &&
          worldY <= drawY + height
      ) {
        return prop;
      }
    }

    return null;
  }

  setHoveredPropId(propId) {
    this.hoveredPropId = propId ?? null;
  }
}
