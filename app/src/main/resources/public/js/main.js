import {ActionController} from "./core/actionController.js";
import {Camera} from "./core/camera.js";
import {CanvasRenderer} from "./rendering/canvasRenderer.js";
import {ChatController} from "./chat/chat.js";
import {ContainerDrawer} from "./inventory/containerDrawer.js";
import {CraftingDrawer} from "./crafting/craftingDrawer.js";
import {EditorState} from "./editor/editorState.js";
import {GameNetwork} from "./core/network.js";
import {InputController} from "./core/input.js";
import {InventoryDrawer} from "./inventory/inventoryDrawer.js";
import {ItemTooltip} from "./inventory/itemTooltip.js";
import {KeybindStore} from "./core/keybindStore.js";
import {MapEditor} from "./editor/mapEditor.js";
import {PresetStorage} from "./editor/presetStorage.js";
import {PropDefinitionModal} from "./editor/propDefinitionModal.js";
import {RecipeDefinitionModal} from "./crafting/recipeDefinitionModal.js";
import {SpritePaletteDrawer} from "./editor/spritePaletteDrawer.js";
import {SpriteRegistry} from "./rendering/spriteRegistry.js";
import {WorldState} from "./core/worldState.js";

const STORAGE_KEY_PLAYER_NAME = "mini_mmorpg_player_name";

const worldState = new WorldState();
const canvas = document.getElementById("canvas");
const loginOverlay = document.getElementById("loginOverlay");
const loginForm = document.getElementById("loginForm");
const playerNameInput = document.getElementById("playerNameInput");
const loginError = document.getElementById("loginError");

const sprites = new SpriteRegistry();
await sprites.loadManifest();

const keybindStore = new KeybindStore();
const renderer = new CanvasRenderer(canvas, keybindStore, sprites);
const camera = new Camera(canvas.width, canvas.height);
const tooltip = new ItemTooltip();

const chat = new ChatController({
  isJoined: () => worldState.isJoined,
  onSendChat: (rawText) => network.sendChat(rawText),
});

const savedName = localStorage.getItem(STORAGE_KEY_PLAYER_NAME);
if (savedName) {
  playerNameInput.value = savedName;
}
playerNameInput.focus();

const recipeDefinitionModal = new RecipeDefinitionModal(sprites, {
  onSaveRecipe: (recipe) => network.sendSaveRecipeDefinition(recipe),
});

const craftingDrawer = new CraftingDrawer(sprites, {
  isJoined: () => worldState.isJoined && !chat.isTyping,
  onCraft: (recipeId, stationPropId) => network.sendCraftItem(recipeId, stationPropId),
  onCreateRecipe: (station) => recipeDefinitionModal.open(null, station),
  onEditRecipe: (recipe) => recipeDefinitionModal.open(recipe),
  onCloseSession: () => network.sendClosePropSession(),
});

let inventoryDrawer;
let inputController;

const actionController = new ActionController(sprites, {
  keybindStore,
  worldState,
  network: {
    sendCastAbility: (id, dir, x, y) => network.sendCastAbility(id, dir, x, y),
    sendUseItem: (slotIndex) => network.sendUseItem(slotIndex),
    sendEquipItem: (slotIndex) => network.sendEquipItem(slotIndex),
  },
  getFacingDirection: () => inputController?.facingDirection ?? "DOWN",
  getDraggedInventorySlot: () => inventoryDrawer?.getDraggedSlot() ?? null,
  onToggleEditor: () => editor.toggle(),
  onToggleInventory: () => inventoryDrawer?.toggle(),
  tooltip,
});

const network = new GameNetwork({
  onChatMessage: (message) => {
    chat.appendMessage(message);
    worldState.ingestChatMessage(message);
  },
  onContainerClosed: () => containerDrawer.close(false),
  onContainerState: (containerPacket) => {
    containerDrawer.setState(containerPacket);
    if (!inventoryDrawer.enabled) {
      inventoryDrawer.toggle();
    }
  },
  onInventoryState: (inventoryPacket) => {
    inventoryDrawer.setState(inventoryPacket);
    craftingDrawer.syncInventory(inventoryPacket);
    actionController.syncInventory(inventoryPacket);
  },
  onJoinError: (message) => {
    loginError.textContent = message.reason;
  },
  onMapData: (mapData) => worldState.ingestMapData(mapData),
  onPropDefinitionsUpdated: (msg) => editorState.setPropDefinitions(msg.propDefinitions),
  onRecipesUpdated: (msg) => craftingDrawer.setRecipes(msg.recipes),
  onState: (stateMessage) => worldState.ingestState(stateMessage, performance.now()),
  onStationState: (stationPacket) => craftingDrawer.openStation(stationPacket),
  onWelcome: (welcomeMessage) => {
    craftingDrawer.setRecipes(welcomeMessage.recipes);
    editorState.setActorTemplates(welcomeMessage.actorTemplates);
    editorState.setPropDefinitions(welcomeMessage.propDefinitions);
    recipeDefinitionModal.setItemCatalog(welcomeMessage.itemCatalog);
    actionController.onWelcome(welcomeMessage);
    worldState.setPlayerActorId(welcomeMessage.id);
    loginError.textContent = "";
    loginOverlay.style.display = "none";
    canvas.focus();
    chat.show();
  },
});

const editorState = new EditorState();
const presetStorage = new PresetStorage();

const editor = new MapEditor(canvas, editorState, {
  worldState,
  isJoined: () => worldState.isJoined && !chat.isTyping,
  onPlaceProp: (definitionId, x, y, customText) => network.sendPlaceProp(definitionId, x, y,
      customText),
  onRemoveProp: (propId) => network.sendRemoveProp(propId),
  onSetTileProperties: (tileX, tileY, properties) => network.sendSetTileProperties(tileX, tileY,
      properties),
  onSetTileSpawn: (tileX, tileY, spawnConfig) => network.sendSetTileSpawn(tileX, tileY,
      spawnConfig),
  onSetTileWarp: (tileX, tileY, warpTarget) => network.sendSetTileWarp(tileX, tileY, warpTarget),
  screenToWorld: (screenX, screenY) => camera.screenToWorld(screenX, screenY),
});

const propDefinitionModal = new PropDefinitionModal(sprites, editorState, {
  onSaveDefinition: (definition) => network.sendSavePropDefinition(definition),
  onDeleteDefinition: (definitionId) => network.sendDeletePropDefinition(definitionId),
});

const paletteDrawer = new SpritePaletteDrawer(sprites, editorState, presetStorage, {
  onCreatePropDefinition: () => propDefinitionModal.open(),
  onEditPropDefinition: (def) => propDefinitionModal.open(def),
  onClonePropDefinition: (def) => propDefinitionModal.openClone(def),
});

const containerDrawer = new ContainerDrawer(sprites, {
  getDraggedPlayerSlot: () => inventoryDrawer?.getDraggedSlot() ?? null,
  consumeDraggedPlayerSlot: () => inventoryDrawer?.consumeDraggedSlot() ?? null,
  onCloseSession: () => network.sendClosePropSession(),
  onSetAutoRelock: (propId, enabled) => network.sendSetPropAutoRelock(propId, enabled),
  onTransferItem: (propId, direction, fromSlotIndex, toSlotIndex = null, quantity = null) => {
    network.sendTransferContainerItem(propId, direction, fromSlotIndex, toSlotIndex, quantity);
  },
  tooltip,
});

inventoryDrawer = new InventoryDrawer(sprites, {
  keybindStore,
  getDraggedContainerSlot: () => containerDrawer.isDraggingItem() ? {slotIndex: 0} : null,
  consumeDraggedContainerSlot: () => containerDrawer.consumeDraggedSlot(),
  onDropSlot: (inventorySlotIndex, quantity) => {
    if (containerDrawer.canAcceptDeposits()) {
      network.sendTransferContainerItem(containerDrawer.propId, "PLAYER_TO_CONTAINER",
          inventorySlotIndex, null, null);
      return;
    }
    network.sendDropItem(inventorySlotIndex, quantity);
  },
  onMoveSlot: (fromSlotIndex, toSlotIndex, quantity = null) => {
    network.sendMoveInventoryItem(fromSlotIndex, toSlotIndex, quantity);
  },
  onReceiveFromContainer: (fromContainerSlotIndex, toBagSlotIndex, quantity = null) => {
    if (!containerDrawer.isOpen()) {
      return;
    }
    network.sendTransferContainerItem(containerDrawer.propId, "CONTAINER_TO_PLAYER",
        fromContainerSlotIndex, toBagSlotIndex, quantity);
  },
  onUnequipSlot: (slot) => network.sendUnequipItem(slot),
  onUseOrEquipSlot: (inventorySlotIndex, slotItem) => {
    if (slotItem?.equipmentSlot) {
      network.sendEquipItem(inventorySlotIndex);
    } else {
      network.sendUseItem(inventorySlotIndex);
    }
  },
  tooltip,
});

canvas.addEventListener("dragover", (event) => {
  if (inventoryDrawer.isDraggingItem()) {
    event.preventDefault();
    if (event.dataTransfer) {
      event.dataTransfer.dropEffect = event.shiftKey ? "copy" : "move";
    }
  }
});

canvas.addEventListener("drop", (event) => {
  if (!inventoryDrawer.isDraggingItem()) {
    return;
  }
  event.preventDefault();
  const dragged = inventoryDrawer.consumeDraggedSlot();
  if (!dragged) {
    return;
  }
  const dropQuantity = event.shiftKey ? 1 : dragged.item.quantity;
  network.sendDropItem(dragged.slotIndex, dropQuantity);
});

inputController = new InputController(canvas, {
  worldState,
  keybindStore,
  isEnabled: () => worldState.isJoined && !chat.isTyping,
  isEditorActive: () => editor.enabled,
  hasPendingTargetedCast: () => actionController.hasPendingTargetedCast(),
  onConfirmTargetedCast: (worldX, worldY) => actionController.confirmTargetedCast(worldX, worldY),
  onCancelTargetedCast: () => actionController.cancelTargetedCast(),
  onActionTriggered: (actionId) => actionController.handleActionTriggered(actionId),
  onAttack: (direction) => network.sendAttack(direction),
  onBlock: (isBlocking) => network.sendBlock(isBlocking),
  onInteract: (targetPropId) => network.sendInteract(targetPropId),
  onMove: (dx, dy) => network.sendMove(dx, dy),
  onPickupItem: (groundItemId = null) => network.sendPickupItem(groundItemId),
  onSelectTarget: (targetActorId) => network.sendSelectTarget(targetActorId),
  onToggleHitboxes: () => renderer.toggleHitboxes(),
  screenToWorld: (screenX, screenY) => camera.screenToWorld(screenX, screenY),
});

loginForm.addEventListener("submit", (submitEvent) => {
  submitEvent.preventDefault();
  const chosenName = playerNameInput.value.trim();
  if (!chosenName) {
    return;
  }
  loginError.textContent = "";
  localStorage.setItem(STORAGE_KEY_PLAYER_NAME, chosenName);
  network.sendJoin(chosenName);
});

function renderFrame(nowMs) {
  const {actors, projectiles, playerActor, targetActorId} = worldState.sampleFrame(nowMs);

  camera.follow(playerActor, worldState.currentMap);

  craftingDrawer.renderAnimations(nowMs);
  containerDrawer.renderAnimations(nowMs);
  inventoryDrawer.renderAnimations(nowMs);
  paletteDrawer.renderAnimations(nowMs);
  actionController.renderAnimations(nowMs);
  renderer.render({
    actors,
    camera,
    editor,
    effects: worldState.effects,
    groundItems: worldState.groundItems,
    projectiles,
    props: worldState.props,
    currentMap: worldState.currentMap,
    nowMs,
    playerActorId: worldState.playerActorId,
    speechBubbles: worldState.speechBubbles,
    targetActorId,
    hoveredPropId: worldState.hoveredPropId,
  });
  requestAnimationFrame(renderFrame);
}

requestAnimationFrame(renderFrame);
