import {TileMapRenderer} from "./tileMapRenderer.js";
import {ActorRenderer} from "./actorRenderer.js";
import {EffectsRenderer} from "./effectsRenderer.js";
import {SpeechBubbleRenderer} from "./speechBubbleRenderer.js";
import {EditorHudRenderer} from "./editorHudRenderer.js";

export class CanvasRenderer {
  constructor(canvas, spriteRegistry) {
    this.canvas = canvas;
    this.context = canvas.getContext("2d");
    this.context.imageSmoothingEnabled = false;
    this.showHitboxes = false;

    this.tileMapRenderer = new TileMapRenderer(this.context, spriteRegistry);
    this.actorRenderer = new ActorRenderer(this.context, spriteRegistry);
    this.effectsRenderer = new EffectsRenderer(this.context, spriteRegistry);
    this.speechBubbleRenderer = new SpeechBubbleRenderer(this.context);
    this.editorHudRenderer = new EditorHudRenderer(this.context, spriteRegistry);
  }

  render({
    actors,
    camera,
    editor,
    effects,
    map,
    nowMs,
    playerActorId,
    projectiles,
    speechBubbles,
    targetActorId = null,
  }) {
    const {context, canvas} = this;
    context.clearRect(0, 0, canvas.width, canvas.height);

    context.save();
    context.translate(-Math.round(camera.x), -Math.round(camera.y));

    const playerActor = actors.find(actor => actor.id === playerActorId) ?? null;

    this.tileMapRenderer.renderGround(map, camera, canvas.width, canvas.height, nowMs);
    const actorBoundsById = this.actorRenderer.render(
        actors, playerActorId, targetActorId, this.showHitboxes, nowMs
    );
    this.effectsRenderer.renderProjectiles(projectiles, nowMs);
    this.effectsRenderer.renderSlashes(effects.slashes, nowMs);
    this.tileMapRenderer.renderForeground(map, camera, canvas.width, canvas.height, nowMs);
    this.tileMapRenderer.renderOverlays(map, camera, canvas.width, canvas.height, editor.enabled,
        nowMs);
    this.editorHudRenderer.renderWorldCursor(map, editor);
    this.effectsRenderer.renderFloatingTexts(effects.floatingTexts);
    this.speechBubbleRenderer.render(
        actors, actorBoundsById, speechBubbles, camera, canvas.width, nowMs
    );

    context.restore();

    this.editorHudRenderer.renderScreenOverlay(
        editor, map, playerActor, canvas.width, canvas.height
    );
  }

  toggleHitboxes() {
    this.showHitboxes = !this.showHitboxes;
  }
}
