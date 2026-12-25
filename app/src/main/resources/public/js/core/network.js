export class GameNetwork {
  constructor({
    onWelcome,
    onJoinError,
    onMapData,
    onState,
    onChatMessage,
  }) {
    const protocol = window.location.protocol === "https" ? "wss" : "ws";
    this.socket = new WebSocket(`${protocol}://${window.location.host}/ws`);

    this.socket.onmessage = (event) => {
      const message = JSON.parse(event.data);

      switch (message.type) {
        case "WELCOME":
          onWelcome(message);
          break;
        case "JOIN_ERROR":
          onJoinError(message);
          break;
        case "MAP_DATA":
          onMapData(message);
          break;
        case "STATE":
          onState(message);
          break;
        case "CHAT_MESSAGE":
          onChatMessage(message);
          break;
      }
    };
  }

  sendJoin(playerName) {
    this.#send({type: "JOIN", playerName});
  }

  sendMove(dx, dy) {
    this.#send({type: "MOVE", dx, dy});
  }

  sendAttack(direction) {
    this.#send({type: "ATTACK", direction});
  }

  sendRangedAttack(direction) {
    this.#send({type: "RANGED_ATTACK", direction});
  }

  sendChat(rawText) {
    this.#send({type: "CHAT", rawText});
  }

  sendSelectTarget(targetActorId) {
    this.#send({type: "SELECT_TARGET", targetActorId});
  }

  sendSetTileProperties(tileX, tileY, tileProperties = {}) {
    const {
      spriteId = null,
      foregroundSpriteId = null,
      blocksWalking = null,
      blocksFlying = null
    } = tileProperties;
    this.#send({
      type: "SET_TILE_PROPERTIES",
      tileX,
      tileY,
      spriteId,
      foregroundSpriteId,
      blocksWalking,
      blocksFlying
    });
  }

  sendSetTileWarp(tileX, tileY, warpTarget = null) {
    this.#send({
      type: "SET_TILE_WARP",
      tileX,
      tileY,
      targetMapId: warpTarget?.targetMapId ?? null,
      worldCoordinate: warpTarget?.worldCoordinate ?? null,
      targetTileX: warpTarget?.targetTileX ?? 0,
      targetTileY: warpTarget?.targetTileY ?? 0,
    });
  }

  sendSetTileSpawn(tileX, tileY, spawnConfig = null) {
    this.#send({
      type: "SET_TILE_SPAWN",
      tileX,
      tileY,
      templateId: spawnConfig?.templateId ?? null,
      nameOverride: spawnConfig?.nameOverride ?? null,
    });
  }

  #send(payload) {
    if (this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(JSON.stringify(payload));
    }
  }
}
