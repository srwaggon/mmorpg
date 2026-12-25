import {TOOL_MODES} from "./tileBrush.js";

function formatRespawnSeconds(respawnDelayMs) {
  if (!Number.isFinite(respawnDelayMs) || respawnDelayMs <= 0) {
    return "Instant";
  }
  const seconds = Math.round(respawnDelayMs / 100) / 10;
  return `${seconds}s`;
}

export class SpawnConfigPanel {
  constructor(spriteRegistry, editorState) {
    this.spriteRegistry = spriteRegistry;
    this.state = editorState;
    this.lastRenderedTemplateSignature = "";

    this.root = document.createElement("div");
    this.root.className = "sprite-palette-section";

    this.#buildDom();
    this.state.subscribe((state) => this.#syncFromState(state));
  }

  get element() {
    return this.root;
  }

  #buildDom() {
    const header = document.createElement("div");
    header.className = "sprite-palette-header";
    header.textContent = "SPAWN TEMPLATE";

    const form = document.createElement("div");
    form.className = "sprite-palette-preset-form";

    const nameField = document.createElement("label");
    nameField.className = "sprite-palette-field";

    const caption = document.createElement("span");
    caption.className = "sprite-palette-field-label";
    caption.textContent = "Name";

    this.nameInput = document.createElement("input");
    this.nameInput.type = "text";
    this.nameInput.className = "sprite-palette-input";
    this.nameInput.placeholder = "Optional name override...";
    this.nameInput.addEventListener("keydown", (event) => {
      event.stopPropagation();
      if (event.code === "Enter") {
        this.nameInput.blur();
      }
    });
    this.nameInput.addEventListener("input", () => {
      this.state.setSpawnNameOverride(this.nameInput.value);
    });

    nameField.append(caption, this.nameInput);

    const hint = document.createElement("div");
    hint.className = "sprite-palette-hint";
    hint.textContent = "LMB: Place | RMB: Remove | MMB/Alt+LMB: Pick";

    form.append(nameField, hint);

    this.templateList = document.createElement("div");
    this.templateList.className = "sprite-palette-preset-list sprite-palette-preset-list--tall";

    this.root.append(header, form, this.templateList);
  }

  #syncFromState(state) {
    this.root.hidden = state.toolMode !== TOOL_MODES.SPAWN;

    if (document.activeElement !== this.nameInput) {
      this.nameInput.value = state.spawnSelection.nameOverride ?? "";
    }

    const signature = `${state.spawnSelection.templateId}|${state.actorTemplates.map((t) => t.id).join(",")}`;
    if (signature !== this.lastRenderedTemplateSignature) {
      this.lastRenderedTemplateSignature = signature;
      this.#renderTemplateList(state.actorTemplates, state.spawnSelection.templateId);
    }
  }

  #renderTemplateList(templates, selectedTemplateId) {
    this.templateList.innerHTML = "";
    this.templateThumbEntries = [];
    for (const template of templates) {
      this.templateList.appendChild(this.#createTemplateCard(template, template.id === selectedTemplateId));
    }
  }

  #createTemplateCard(template, isSelected) {
    const row = document.createElement("div");
    row.className = "sprite-palette-preset-item";
    if (isSelected) {
      row.classList.add("is-selected");
    }

    const thumb = document.createElement("canvas");
    thumb.className = "sprite-palette-thumb sprite-palette-thumb--small";
    thumb.width = 20;
    thumb.height = 20;
    if (template.spriteId) {
      const drewSprite = template.spriteId
          ? this.spriteRegistry.renderThumbnail(thumb, template.spriteId)
          : false;
      if (!drewSprite) {
        const thumbContext = thumb.getContext("2d");
        thumbContext.fillStyle = template.color || "#64748b";
        thumbContext.fillRect(3, 3, thumb.width - 6, thumb.height - 6);
      }
    }

    const info = document.createElement("div");
    info.className = "sprite-palette-preset-meta";
    info.textContent = `${template.name} (${formatRespawnSeconds(template.respawnDelayMs)})`;
    info.title = `${template.name} [${template.id}]`;

    const badges = document.createElement("span");
    badges.className = "sprite-palette-badges";
    for (const factionId of template.factions ?? []) {
      const badge = document.createElement("span");
      badge.className = "sprite-palette-badge sprite-palette-badge--neutral";
      badge.textContent = factionId;
      badges.appendChild(badge);
    }

    const fallbackColor = template.color || "#64748b";
    this.spriteRegistry.renderThumbnail(thumb, template.spriteId, {fallbackColor});
    this.templateThumbEntries.push({thumb, spriteId: template.spriteId, fallbackColor});

    row.append(thumb, info, badges);
    row.addEventListener("click", () => this.state.selectSpawnTemplate(template.id));
    return row;
  }

  renderAnimations(nowMs) {
    if (this.root.hidden) {
      return;
    }
    for (const {thumb, spriteId, fallbackColor} of this.templateThumbEntries) {
      this.spriteRegistry.renderThumbnail(thumb, spriteId, {nowMs, fallbackColor});
    }
  }

}
