export class GameNetwork {
  constructor({
    onChatMessage,
    onInventoryState,
    onJoinError,
    onMapData,
    onState,
    onWelcome,
  }) {
    const protocol = window.location.protocol === "https" ? "wss" : "ws";
    this.socket = new WebSocket(`${protocol}://${window.location.host}/ws`);

    this.socket.onmessage = (event) => {
      const message = JSON.parse(event.data);

      switch (message.type) {
        case "CHAT_MESSAGE":
          onChatMessage(message);
          break;
        case "INVENTORY_STATE":
          onInventoryState(message)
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
        case "WELCOME":
          onWelcome(message);
          break;
      }
    };
  }

  sendAttack(direction) {
    this.#send({type: "ATTACK", direction});
  }

  sendBlock(isBlocking) {
    this.#send({type: "BLOCK", isBlocking: Boolean(isBlocking)});
  }

  sendChat(rawText) {
    this.#send({type: "CHAT", rawText});
  }

  sendDropItem(inventorySlotIndex, quantity = 1) {
    this.#send({type: "DROP_ITEM", inventorySlotIndex, quantity});
  }

  sendEquipItem(inventorySlotIndex) {
    this.#send({type: "EQUIP_ITEM", inventorySlotIndex});
  }

  sendInteract(targetPropId = null) {
    this.#send({type: "INTERACT", targetPropId});
  }

  sendJoin(playerName) {
    this.#send({type: "JOIN", playerName});
  }

  sendMove(dx, dy) {
    this.#send({type: "MOVE", dx, dy});
  }

  sendMoveInventoryItem(fromSlotIndex, toSlotIndex, quantity = null) {
    this.#send({type: "MOVE_INVENTORY_ITEM", fromSlotIndex, toSlotIndex, quantity});
  }

  sendPickupItem(groundItemId = null) {
    this.#send({type: "PICKUP_ITEM", groundItemId});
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

  sendSetTileSpawn(tileX, tileY, spawnConfig = null) {
    this.#send({
      type: "SET_TILE_SPAWN",
      tileX,
      tileY,
      templateId: spawnConfig?.templateId ?? null,
      nameOverride: spawnConfig?.nameOverride ?? null,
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

  sendUnequipItem(slot) {
    this.#send({type: "UNEQUIP_ITEM", slot});
  }

  sendUseItem(inventorySlotIndex) {
    this.#send({type: "USE_ITEM", inventorySlotIndex});
  }

  #send(payload) {
    if (this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(JSON.stringify(payload));
    }
  }
}
