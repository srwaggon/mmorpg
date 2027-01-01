const noop = () => {
};

export class GameNetwork {
  constructor({
    onChatMessage,
    onContainerClosed = noop,
    onContainerState = noop,
    onInventoryState,
    onJoinError,
    onMapData,
    onPropDefinitionsUpdated = noop,
    onRecipesUpdated = noop,
    onState,
    onStationState = noop,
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
        case "CONTAINER_CLOSED":
          onContainerClosed(message);
          break;
        case "CONTAINER_STATE":
          onContainerState(message);
          break;
        case "INVENTORY_STATE":
          onInventoryState(message);
          break;
        case "JOIN_ERROR":
          onJoinError(message);
          break;
        case "MAP_DATA":
          onMapData(message);
          break;
        case "PROP_DEFINITIONS_UPDATED":
          onPropDefinitionsUpdated(message);
          break;
        case "RECIPES_UPDATED":
          onRecipesUpdated(message);
          break;
        case "STATE":
          onState(message);
          break;
        case "STATION_STATE":
          onStationState(message);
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

  sendCastAbility(abilityId, direction = null, targetX = null, targetY = null) {
    this.#send({type: "CAST_ABILITY", abilityId, direction, targetX, targetY});
  }

  sendChat(rawText) {
    this.#send({type: "CHAT", rawText});
  }

  sendClosePropSession() {
    this.#send({type: "CLOSE_PROP_SESSION"});
  }

  sendCraftItem(recipeId, stationPropId = null) {
    this.#send({type: "CRAFT_ITEM", recipeId, stationPropId});
  }

  sendDeletePropDefinition(definitionId) {
    this.#send({type: "DELETE_PROP_DEFINITION", definitionId});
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

  sendPlaceProp(definitionId, x, y, customText = null) {
    this.#send({type: "PLACE_PROP", definitionId, x, y, customText});
  }

  sendRemoveProp(propId) {
    this.#send({type: "REMOVE_PROP", propId});
  }

  sendSaveRecipeDefinition(recipe) {
    this.#send({type: "SAVE_RECIPE_DEFINITION", recipe});
  }

  sendSavePropDefinition(definition) {
    this.#send({type: "SAVE_PROP_DEFINITION", definition});
  }

  sendSelectTarget(targetActorId) {
    this.#send({type: "SELECT_TARGET", targetActorId});
  }

  sendSetPropAutoRelock(propId, enabled) {
    this.#send({type: "SET_PROP_AUTO_RELOCK", propId, enabled});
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

  sendTransferContainerItem(propId, direction, fromSlotIndex, toSlotIndex = null, quantity = null) {
    this.#send(
        {type: "TRANSFER_CONTAINER_ITEM", propId, direction, fromSlotIndex, toSlotIndex, quantity});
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
