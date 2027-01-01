import {ActorRenderer} from "./actorRenderer.js";
import {EditorHudRenderer} from "./editorHudRenderer.js";
import {EffectsRenderer} from "./effectsRenderer.js";
import {GroundItemRenderer} from "./groundItemRenderer.js";
import {PropPromptRenderer} from "./propPromptRenderer.js";
import {PropRenderer} from "./propRenderer.js";
import {SpeechBubbleRenderer} from "./speechBubbleRenderer.js";
import {StatusEffectHud} from "./statusEffectHud.js";
import {TileMapRenderer} from "./tileMapRenderer.js";

export class CanvasRenderer {
  constructor(canvas, keybindStore, spriteRegistry) {
    this.canvas = canvas;
    this.context = canvas.getContext("2d");
    this.context.imageSmoothingEnabled = false;
    this.showHitboxes = false;

    this.actorRenderer = new ActorRenderer(this.context, spriteRegistry);
    this.editorHudRenderer = new EditorHudRenderer(this.context, spriteRegistry);
    this.effectsRenderer = new EffectsRenderer(this.context, spriteRegistry);
    this.groundItemRenderer = new GroundItemRenderer(this.context, keybindStore, spriteRegistry);
    this.propRenderer = new PropRenderer(this.context, spriteRegistry);
    this.propPromptRenderer = new PropPromptRenderer(this.context, keybindStore);
    this.speechBubbleRenderer = new SpeechBubbleRenderer(this.context);
    this.statusEffectHud = new StatusEffectHud(this.context, spriteRegistry);
    this.tileMapRenderer = new TileMapRenderer(this.context, spriteRegistry);
  }

  render({
    actors,
    camera,
    editor,
    effects,
    groundItems = [],
    currentMap,
    nowMs,
    playerActorId,
    projectiles,
    props = [],
    speechBubbles,
    targetActorId = null,
    hoveredPropId = null
  }) {
    const {context, canvas} = this;
    context.clearRect(0, 0, canvas.width, canvas.height);

    context.save();
    context.translate(-Math.round(camera.x), -Math.round(camera.y));

    const playerActor = actors.find(actor => actor.id === playerActorId) ?? null;

    this.tileMapRenderer.renderGround(currentMap, camera, canvas.width, canvas.height, nowMs);
    const actorBoundsById = this.#renderDepthSortedEntities(
        actors, groundItems, props, playerActor, playerActorId, targetActorId, nowMs
    );
    this.effectsRenderer.renderProjectiles(projectiles, nowMs);
    this.effectsRenderer.renderSlashes(effects.slashes, nowMs);
    this.tileMapRenderer.renderForeground(currentMap, camera, canvas.width, canvas.height, nowMs);
    this.tileMapRenderer.renderOverlays(currentMap, camera, canvas.width, canvas.height, editor.enabled,
        nowMs);
    this.editorHudRenderer.renderWorldCursor(currentMap, editor);
    this.propPromptRenderer.render(props, playerActor, hoveredPropId, editor.enabled);
    this.effectsRenderer.renderFloatingTexts(effects.floatingTexts);
    this.speechBubbleRenderer.render(
        actors, actorBoundsById, speechBubbles, camera, canvas.width, nowMs
    );

    context.restore();

    this.editorHudRenderer.renderScreenOverlay(
        editor, currentMap, playerActor, canvas.width, canvas.height
    );

    const targetActor = targetActorId ? actors.find(actor => actor.id === targetActorId) ?? null : null;
    this.statusEffectHud.render(playerActor, targetActor, canvas.width, nowMs);

  }

  #renderDepthSortedEntities(
      actors,
      groundItems,
      props,
      playerActor,
      playerActorId,
      targetActorId,
      nowMs
  ) {
    const actorBoundsById = new Map();
    const playerCenterX = playerActor ? playerActor.x + playerActor.width / 2 : null;
    const playerCenterY = playerActor ? playerActor.y + playerActor.height / 2 : null;

    const renderables = [];

    for (const actor of actors) {
      renderables.push({
        sortY: actor.y + actor.height,
        draw: () => this.actorRenderer.renderSingle(
            actor, playerActorId, targetActorId, this.showHitboxes, nowMs, actorBoundsById
        ),
      });
    }

    for (const groundItem of groundItems) {
      renderables.push({
        sortY: groundItem.y + 7,
        draw: () => this.groundItemRenderer.renderSingle(
            groundItem, playerCenterX, playerCenterY, nowMs
        ),
      });
    }

    for (const prop of props) {
      renderables.push({
        sortY: prop.y,
        draw: () => this.propRenderer.renderSingle(prop, this.showHitboxes, nowMs),
      });
    }

    renderables.sort((first, second) => first.sortY - second.sortY);

    for (const renderable of renderables) {
      renderable.draw();
    }

    return actorBoundsById;
  }


  toggleHitboxes() {
    this.showHitboxes = !this.showHitboxes;
  }
}
