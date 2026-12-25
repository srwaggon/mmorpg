import {TileMapRenderer} from "./rendering/tileMapRenderer.js";
import {ActorRenderer} from "./rendering/actorRenderer.js";
import {EffectsRenderer} from "./rendering/effectsRenderer.js";
import {SpeechBubbleRenderer} from "./rendering/speechBubbleRenderer.js";
import {EditorHudRenderer} from "./rendering/editorHudRenderer.js";

export class CanvasRenderer {
  constructor(canvas, sprites) {
    this.canvas = canvas;
    this.context = canvas.getContext("2d");
    this.context.imageSmoothingEnabled = false;
    this.showHitboxes = false;

    this.tileMapRenderer = new TileMapRenderer(this.context, sprites);
    this.actorRenderer = new ActorRenderer(this.context, sprites);
    this.effectsRenderer = new EffectsRenderer(this.context, sprites);
    this.speechBubbleRenderer = new SpeechBubbleRenderer(this.context);
    this.editorHudRenderer = new EditorHudRenderer(this.context);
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

    this.tileMapRenderer.render(map, camera, canvas.width, canvas.height, editor.enabled, nowMs);
    this.editorHudRenderer.renderWorldCursor(map, editor);
    const actorBoundsById = this.actorRenderer.render(
        actors, playerActorId, targetActorId, this.showHitboxes, nowMs
    );
    this.effectsRenderer.renderProjectiles(projectiles, nowMs);
    this.effectsRenderer.renderSlashes(effects.slashes, nowMs);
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
