import {TOOL_MODES} from "./tileBrush.js";

function formatRespawnSeconds(respawnDelayMs) {
  if (!Number.isFinite(respawnDelayMs) || respawnDelayMs <= 0) {
    return "Instant";
  }
  const seconds = Math.round(respawnDelayMs / 100) / 10;
  return `${seconds}s`;
}

function parseCategorySegments(categoryPath) {
  if (!categoryPath) {
    return [];
  }
  return categoryPath
      .replace(/\\/g, "/")
      .split("/")
      .filter(Boolean);
}

function matchesPrefix(segments, prefixSegments) {
  if (prefixSegments.length > segments.length) {
    return false;
  }
  for (let index = 0; index < prefixSegments.length; index++) {
    if (segments[index] !== prefixSegments[index]) {
      return false;
    }
  }
  return true;
}

export class SpawnConfigPanel {
  constructor(spriteRegistry, editorState) {
    this.spriteRegistry = spriteRegistry;
    this.state = editorState;
    this.templates = [];
    this.selectedSegments = [];
    this.templateThumbEntries = [];
    this.lastTemplatesReference = null;
    this.lastSelectedTemplateId = null;

    this.root = document.createElement("div");
    this.root.className = "sprite-palette-section sprite-palette-section--grow";

    this.#buildDom();
    this.state.subscribe((state) => this.#syncFromState(state));
  }

  get element() {
    return this.root;
  }

  #buildDom() {
    const header = document.createElement("div");
    header.className = "sprite-palette-header";

    const title = document.createElement("span");
    title.textContent = "SPAWN TEMPLATE";

    this.resetButton = document.createElement("button");
    this.resetButton.type = "button";
    this.resetButton.className = "sprite-palette-link-btn";
    this.resetButton.textContent = "Reset";
    this.resetButton.title = "Clear folder filters";
    this.resetButton.hidden = true;
    this.resetButton.addEventListener("click", () => {
      this.selectedSegments = [];
      this.#rebuildFilterAndList();
      this.resetButton.blur();
    });

    header.append(title, this.resetButton);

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

    this.directorySelectsContainer = document.createElement("div");
    this.directorySelectsContainer.className = "sprite-palette-section";

    this.templateList = document.createElement("div");
    this.templateList.className = "sprite-palette-preset-list sprite-palette-preset-list--tall";

    this.root.append(header, form, this.directorySelectsContainer, this.templateList);
  }

  #syncFromState(state) {
    this.root.hidden = state.toolMode !== TOOL_MODES.SPAWN;

    if (document.activeElement !== this.nameInput) {
      this.nameInput.value = state.spawnSelection.nameOverride ?? "";
    }

    if (state.actorTemplates !== this.lastTemplatesReference) {
      this.lastTemplatesReference = state.actorTemplates;
      this.templates = state.actorTemplates.map((template) => ({
        template,
        categorySegments: parseCategorySegments(template.categoryPath),
      }));
      this.selectedSegments = [];
      this.lastSelectedTemplateId = state.spawnSelection.templateId;
      this.#rebuildFilterAndList();
      return;
    }

    if (state.spawnSelection.templateId !== this.lastSelectedTemplateId) {
      this.lastSelectedTemplateId = state.spawnSelection.templateId;
      for (const row of this.templateList.querySelectorAll(".sprite-palette-preset-item")) {
        row.classList.toggle("is-selected", row.dataset.templateId === this.lastSelectedTemplateId);
      }
    }
  }

  #rebuildFilterAndList() {
    this.#renderDirectorySelects();
    this.resetButton.hidden = this.selectedSegments.length === 0;
    this.#renderTemplateList();
  }

  #collectChildFoldersAtDepth(prefixSegments) {
    const depth = prefixSegments.length;
    const folderNames = new Set();

    for (const entry of this.templates) {
      if (entry.categorySegments.length > depth && matchesPrefix(entry.categorySegments, prefixSegments)) {
        folderNames.add(entry.categorySegments[depth]);
      }
    }

    return Array.from(folderNames).sort((first, second) => first.localeCompare(second));
  }

  #renderDirectorySelects() {
    this.directorySelectsContainer.innerHTML = "";

    for (let depth = 0; depth <= this.selectedSegments.length; depth++) {
      const prefixSegments = this.selectedSegments.slice(0, depth);
      const childFolders = this.#collectChildFoldersAtDepth(prefixSegments);

      if (childFolders.length === 0) {
        break;
      }

      const select = document.createElement("select");
      select.className = "sprite-palette-select";

      const allOption = document.createElement("option");
      allOption.value = "";
      allOption.textContent = depth === 0
          ? "All Folders"
          : `All in ${prefixSegments[depth - 1]}`;
      select.appendChild(allOption);

      for (const folderName of childFolders) {
        const option = document.createElement("option");
        option.value = folderName;
        option.textContent = folderName;
        select.appendChild(option);
      }

      select.value = this.selectedSegments[depth] ?? "";
      select.addEventListener("change", () => {
        const chosenFolder = select.value;
        this.selectedSegments = chosenFolder
            ? [...this.selectedSegments.slice(0, depth), chosenFolder]
            : this.selectedSegments.slice(0, depth);
        this.#rebuildFilterAndList();
        select.blur();
      });

      this.directorySelectsContainer.appendChild(select);
    }
  }

  #renderTemplateList() {
    this.templateList.innerHTML = "";
    this.templateThumbEntries = [];

    const selectedTemplateId = this.state.spawnSelection.templateId;
    const matchingEntries = this.templates.filter((entry) =>
        matchesPrefix(entry.categorySegments, this.selectedSegments)
    );

    for (const {template} of matchingEntries) {
      this.templateList.appendChild(
          this.#createTemplateCard(template, template.id === selectedTemplateId)
      );
    }
  }

  #createTemplateCard(template, isSelected) {
    const row = document.createElement("div");
    row.className = "sprite-palette-preset-item";
    row.dataset.templateId = template.id;
    if (isSelected) {
      row.classList.add("is-selected");
    }

    const thumb = document.createElement("canvas");
    thumb.className = "sprite-palette-thumb sprite-palette-thumb--small";
    thumb.width = 20;
    thumb.height = 20;

    const fallbackColor = template.color || "#64748b";
    this.spriteRegistry.renderThumbnail(thumb, template.spriteId, {fallbackColor});
    this.templateThumbEntries.push({thumb, spriteId: template.spriteId, fallbackColor});

    const info = document.createElement("div");
    info.className = "sprite-palette-preset-meta";
    info.textContent = `${template.name} (${formatRespawnSeconds(template.respawnDelayMs)})`;
    info.title = template.categoryPath
        ? `${template.name} [${template.categoryPath}/${template.id}]`
        : `${template.name} [${template.id}]`;

    const badges = document.createElement("span");
    badges.className = "sprite-palette-badges";
    for (const factionId of template.factions ?? []) {
      const badge = document.createElement("span");
      badge.className = "sprite-palette-badge sprite-palette-badge--neutral";
      badge.textContent = factionId;
      badges.appendChild(badge);
    }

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
