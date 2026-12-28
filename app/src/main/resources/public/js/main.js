import {Camera} from "./core/camera.js";
import {CanvasRenderer} from "./rendering/canvasRenderer.js";
import {ChatController} from "./chat/chat.js";
import {ContainerDrawer} from "./inventory/containerDrawer.js";
import {EditorState} from "./editor/editorState.js";
import {EffectManager} from "./core/effects.js";
import {GameNetwork} from "./core/network.js";
import {InputController} from "./core/input.js";
import {InventoryDrawer} from "./inventory/inventoryDrawer.js";
import {MapEditor} from "./editor/mapEditor.js";
import {PresetStorage} from "./editor/presetStorage.js";
import {SnapshotInterpolator} from "./core/interpolator.js";
import {SpeechBubbleStore} from "./chat/speechBubbles.js";
import {SpritePaletteDrawer} from "./editor/spritePaletteDrawer.js";
import {SpriteRegistry} from "./rendering/spriteRegistry.js";


const STORAGE_KEY_PLAYER_NAME = "mini_mmorpg_player_name";

const canvas = document.getElementById("canvas");
const loginOverlay = document.getElementById("loginOverlay");
const loginForm = document.getElementById("loginForm");
const playerNameInput = document.getElementById("playerNameInput");
const loginError = document.getElementById("loginError");

const sprites = new SpriteRegistry();
await sprites.loadManifest();

const interpolator = new SnapshotInterpolator();
const effects = new EffectManager();
const renderer = new CanvasRenderer(canvas, sprites);
const camera = new Camera(canvas.width, canvas.height);
const speechBubbles = new SpeechBubbleStore();
const chat = new ChatController({
  isJoined: () => playerActorId !== null,
  onSendChat: (rawText) => network.sendChat(rawText)
});

let playerActorId = null;
let currentMap = null;
let pendingMap = null;
let groundItems = [];
let props = [];

let inventoryDrawer;

const savedName = localStorage.getItem(STORAGE_KEY_PLAYER_NAME);
if (savedName) {
  playerNameInput.value = savedName;
}
playerNameInput.focus();

function findActor(actorId, actors) {
  return actors.find(actor => actor.id === actorId);
}

const network = new GameNetwork(
    {
      onChatMessage: (message) => {
        chat.appendMessage(message);
        speechBubbles.upsertFromChatPacket(message);
      },
      onContainerClosed: () => {
        containerDrawer.close(false);
      },
      onContainerState: (containerPacket) => {
        containerDrawer.setState(containerPacket);
        if (!inventoryDrawer.enabled) {
          inventoryDrawer.toggle();
        }
      },
      onStationState: (stationPacket) => {
        if (stationPacket.propId && stationPacket.displayName) {
          chat.appendMessage({
            channelId: "SYSTEM",
            senderName: "System",
            colorHex: "#38bdf8",
            text: `Using station: ${stationPacket.displayName} (${stationPacket.stationType} T${stationPacket.tier})`,
          });
        }
      },
      onInventoryState: (inventoryPacket) => {
        inventoryDrawer.setState(inventoryPacket);
      },
      onJoinError: (message) => {
        loginError.textContent = message.reason;
      },
      onMapData: (mapData) => {
        if (!currentMap) {
          currentMap = mapData;
          groundItems = [];
          props = [];
          interpolator.clear();
        } else {
          pendingMap = mapData;
        }
      },
      onState: (stateMessage) => {
        if (pendingMap && stateMessage.mapId !== pendingMap.mapId) {
          return;
        }

        const now = performance.now();
        const incomingActors = stateMessage.actors || [];
        const incomingProjectiles = stateMessage.projectiles || [];
        groundItems = stateMessage.groundItems || [];
        props = Array.isArray(stateMessage.props) ? stateMessage.props : [];

        const incomingEvents = stateMessage.events || [];

        if (pendingMap && stateMessage.mapId === pendingMap.mapId) {
          currentMap = pendingMap;
          pendingMap = null;
          effects.clear();
          interpolator.seed(incomingActors, incomingProjectiles, now);
        } else {
          interpolator.push(incomingActors, incomingProjectiles, now);
        }

        for (const gameEvent of incomingEvents) {
          if (gameEvent.kind === "TILE_UPDATED" && currentMap && currentMap.mapId
              === gameEvent.mapId) {
            currentMap.tiles[gameEvent.tileY][gameEvent.tileX] = gameEvent.tile;
          }

          if (gameEvent.kind === "MAP_SPAWNS_UPDATED" && currentMap && gameEvent.mapId === currentMap.mapId) {
            currentMap.spawns = gameEvent.spawns;
          }
        }
        effects.ingest(stateMessage.events || [], now);
      },
      onWelcome: (welcomeMessage) => {
        playerActorId = welcomeMessage.id;
        editorState.setActorTemplates(welcomeMessage.actorTemplates);
        editorState.setPropDefinitions(welcomeMessage.propDefinitions);
        loginError.textContent = "";
        loginOverlay.style.display = "none";
        canvas.focus();
        chat.show();
      },
    });

const editorState = new EditorState();
const presetStorage = new PresetStorage();


const editor = new MapEditor(canvas, editorState, {
  getCurrentMap: () => currentMap,
  getProps: () => props,
  isJoined: () => playerActorId !== null && !chat.isTyping,
  onPlaceProp: (definitionId, x, y, customText) => network.sendPlaceProp(definitionId, x, y, customText),
  onRemoveProp: (propId) => network.sendRemoveProp(propId),
  onSetTileProperties: (tileX, tileY, properties) => network.sendSetTileProperties(tileX, tileY, properties),
  onSetTileSpawn: (tileX, tileY, spawnConfig) => network.sendSetTileSpawn(tileX, tileY, spawnConfig),
  onSetTileWarp: (tileX, tileY, warpTarget) => network.sendSetTileWarp(tileX, tileY, warpTarget),
  screenToWorld: (screenX, screenY) => camera.screenToWorld(screenX, screenY),
});

const paletteDrawer = new SpritePaletteDrawer(sprites, editorState, presetStorage);

const containerDrawer = new ContainerDrawer(sprites, {
  getDraggedPlayerSlot: () => inventoryDrawer?.getDraggedSlot() ?? null,
  consumeDraggedPlayerSlot: () => inventoryDrawer?.consumeDraggedSlot() ?? null,
  onCloseSession: () => network.sendClosePropSession(),
  onTransferItem: (propId, direction, fromSlotIndex, toSlotIndex = null, quantity = null) => {
    network.sendTransferContainerItem(propId, direction, fromSlotIndex, toSlotIndex, quantity);
  },
});

inventoryDrawer = new InventoryDrawer(sprites, {
  getDraggedContainerSlot: () => containerDrawer.isDraggingItem() ? {slotIndex: 0} : null,
  consumeDraggedContainerSlot: () => containerDrawer.consumeDraggedSlot(),
  isJoined: () => playerActorId !== null && !chat.isTyping,
  onDropSlot: (inventorySlotIndex, quantity) => {
    if (containerDrawer.canAcceptDeposits()) {
      network.sendTransferContainerItem(
          containerDrawer.propId,
          "PLAYER_TO_CONTAINER",
          inventorySlotIndex,
          null,
          null
      );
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
    network.sendTransferContainerItem(
        containerDrawer.propId,
        "CONTAINER_TO_PLAYER",
        fromContainerSlotIndex,
        toBagSlotIndex,
        quantity
    );
  },
  onUnequipSlot: (slot) => network.sendUnequipItem(slot),
  onUseOrEquipSlot: (inventorySlotIndex, slotItem) => {
    if (slotItem?.equipmentSlot) {
      network.sendEquipItem(inventorySlotIndex);
    } else {
      network.sendUseItem(inventorySlotIndex);
    }
  },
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


new InputController(canvas, {
  getActors: () => interpolator.sample().actors,
  getMyPlayer: () => findActor(playerActorId, interpolator.sample().actors),
  getGroundItems: () => groundItems,
  getProps: () => props,
  isEnabled: () => playerActorId !== null && !chat.isTyping,
  isEditorActive: () => editor.enabled,
  onAttack: (direction) => network.sendAttack(direction),
  onBlock: (isBlocking) => network.sendBlock(isBlocking),
  onInteract: (targetPropId) => network.sendInteract(targetPropId),
  onMove: (dx, dy) => network.sendMove(dx, dy),
  onPickupItem: (groundItemId = null) => network.sendPickupItem(groundItemId),
  onSelectTarget: (targetActorId) => network.sendSelectTarget(targetActorId),
  onToggleInterpolation: () => interpolator.toggle(),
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
  effects.update(nowMs);
  const {
    actors,
    projectiles
  } = interpolator.sample(nowMs);

  const playerActor = findActor(playerActorId, actors);

  camera.follow(playerActor, currentMap);

  inventoryDrawer.renderAnimations(nowMs);
  containerDrawer.renderAnimations(nowMs);
  paletteDrawer.renderAnimations(nowMs);

  renderer.render(
      {
        actors,
        camera,
        editor,
        effects,
        groundItems,
        projectiles,
        props,
        currentMap,
        nowMs,
        playerActorId,
        speechBubbles,
        targetActorId: playerActor?.targetActorId ?? null
      });

  requestAnimationFrame(renderFrame);
}

requestAnimationFrame(renderFrame);
