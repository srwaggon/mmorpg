export class GameNetwork {
  constructor({
    onWelcome,
    onJoinError,
    onMapData,
    onState,
    onTileUpdated,
    onChatMessage,
    onSelectTarget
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

  sendPaintTile(tileX, tileY, tileTemplateId) {
    this.#send({type: "PAINT_TILE", tileX, tileY, tileTemplateId});
  }

  sendChat(rawText) {
    this.#send({type: "CHAT", rawText});
  }

  sendSelectTarget(targetActorId) {
    this.#send({type: "SELECT_TARGET", targetActorId});
  }

  sendSetTileWarp(tileX, tileY, targetMapId, targetTileX = 0, targetTileY = 0) {
    this.#send({
      type: "SET_TILE_WARP",
      tileX,
      tileY,
      targetMapId,
      targetTileX,
      targetTileY
    });
  }

  sendSetTileProperties(tileX, tileY, tileProperties = {}) {
    const {
      spriteId = null,
      blocksWalking = null,
      blocksFlying = null
    } = tileProperties
    this.#send({
      type: "SET_TILE_PROPERTIES",
      tileX,
      tileY,
      spriteId,
      blocksWalking,
      blocksFlying
    });
  }

  #send(payload) {
    if (this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(JSON.stringify(payload));
    }
  }
}
