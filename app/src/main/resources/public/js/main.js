import {GameNetwork} from "./core/network.js";
import {SnapshotInterpolator} from "./core/interpolator.js";
import {EffectManager} from "./core/effects.js";
import {InputController} from "./core/input.js";
import {CanvasRenderer} from "./rendering/canvasRenderer.js";
import {Camera} from "./core/camera.js";
import {SpriteRegistry} from "./rendering/spriteRegistry.js";
import {MapEditor} from "./editor/mapEditor.js";
import {ChatController} from "./chat/chat.js";
import {SpeechBubbleStore} from "./chat/speechBubbles.js";
import {SpritePaletteDrawer} from "./editor/spritePaletteDrawer.js";
import {EditorState} from "./editor/editorState.js";
import {PresetStorage} from "./editor/presetStorage.js";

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
  isJoined: () => playerActorId !== null, onSendChat: (rawText) => network.sendChat(rawText)
});

let playerActorId = null;
let currentMap = null;
let pendingMap = null;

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
      onWelcome: (welcomeMessage) => {
        playerActorId = welcomeMessage.id;
        editorState.setActorTemplates(welcomeMessage.actorTemplates);
        loginError.textContent = "";
        loginOverlay.style.display = "none";
        canvas.focus();
        chat.show();
      },
      onJoinError: (message) => {
        loginError.textContent = message.reason;
      },
      onMapData: (mapData) => {
        if (!currentMap) {
          currentMap = mapData;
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
      onChatMessage: (message) => {
        chat.appendMessage(message);
        speechBubbles.upsertFromChatPacket(message);
      },
    });


const editorState = new EditorState();
const presetStorage = new PresetStorage();


const editor = new MapEditor(canvas, editorState, {
  isJoined: () => playerActorId !== null && !chat.isTyping,
  screenToWorld: (screenX, screenY) => camera.screenToWorld(screenX, screenY),
  getCurrentMap: () => currentMap,
  onSetTileWarp: (tileX, tileY, warpTarget) =>
      network.sendSetTileWarp(tileX, tileY, warpTarget),
  onSetTileProperties: (tileX, tileY, properties) =>
      network.sendSetTileProperties(tileX, tileY, properties),
  onSetTileSpawn: (tileX, tileY, spawnConfig) =>
      network.sendSetTileSpawn(tileX, tileY, spawnConfig)
});


const paletteDrawer = new SpritePaletteDrawer(sprites, editorState, presetStorage);


new InputController(canvas, {
  getActors: () => interpolator.sample().actors,
  getMyPlayer: () => findActor(playerActorId, interpolator.sample().actors),
  isEnabled: () => playerActorId !== null && !chat.isTyping,
  isEditorActive: () => editor.enabled,
  onAttack: (direction) => network.sendAttack(direction),
  onMove: (dx, dy) => network.sendMove(dx, dy),
  onRangedAttack: (direction) => network.sendRangedAttack(direction),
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

  paletteDrawer.renderAnimations(nowMs);

  renderer.render(
      {
        actors,
        camera,
        editor,
        effects,
        projectiles,
        map: currentMap,
        nowMs,
        playerActorId,
        speechBubbles,
        targetActorId: playerActor?.targetActorId ?? null
      });

  requestAnimationFrame(renderFrame);
}

requestAnimationFrame(renderFrame);
