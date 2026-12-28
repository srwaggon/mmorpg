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
          gameEvent.mapId === this.currentMap.mapId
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
}
