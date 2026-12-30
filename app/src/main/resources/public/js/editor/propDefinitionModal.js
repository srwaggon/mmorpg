import {
  createGroup,
  createInput,
  createRow,
  createSelect,
  toInt,
  wrapField,
} from "./propModal/propModalDom.js";
import {
  createCollisionSection,
  createContainerSection,
  createDestructibleSection,
  createDoorSection,
  createHarvestableSection,
  createInteractionSection,
  createShrineSection,
  createSignSection,
  createStationSection,
} from "./propModal/propProfileSections.js";

function ensureModalStylesheetLoaded() {
  if (document.getElementById("prop-definition-modal-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "prop-definition-modal-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("./propDefinitionModal.css", import.meta.url).href;
  document.head.appendChild(link);
}

export class PropDefinitionModal {
  constructor(spriteRegistry, editorState, {onSaveDefinition}) {
    ensureModalStylesheetLoaded();

    this.sprites = spriteRegistry;
    this.editorState = editorState;
    this.onSaveDefinition = onSaveDefinition;

    this.#buildDom();
  }

  open(existingDefinition = null) {
    this.errorLine.textContent = "";
    const isEditing = Boolean(existingDefinition);
    this.titleLabel.textContent = isEditing
        ? `EDIT PROP: ${existingDefinition.id}`
        : "CREATE NEW PROP DEFINITION";

    const def = existingDefinition ?? this.#defaultDefinition();

    this.idInput.value = def.id ?? "";
    this.idInput.disabled = isEditing;
    this.nameInput.value = def.displayName ?? "";
    this.spriteInput.value = def.spriteId ?? "";
    this.widthInput.value = def.renderWidth ?? 16;
    this.heightInput.value = def.renderHeight ?? 16;
    this.anchorSelect.value = def.anchor ?? "BOTTOM_CENTER";

    for (const section of Object.values(this.sections)) {
      section.load(def);
    }

    this.#refreshPreview();
    this.overlay.classList.add("is-open");
    (isEditing ? this.nameInput : this.idInput).focus();
  }

  close() {
    this.overlay.classList.remove("is-open");
  }

  #defaultDefinition() {
    return {
      id: "",
      displayName: "",
      spriteId: this.editorState.brush?.spriteId ?? "wooden_chest",
      renderWidth: 16,
      renderHeight: 16,
      anchor: "BOTTOM_CENTER",
      collisionProfile: {
        offsetX: -7,
        offsetY: -10,
        width: 14,
        height: 10,
        blocksWalking: true,
        blocksProjectiles: false,
      },
    };
  }

  #buildDom() {
    this.overlay = document.createElement("div");
    this.overlay.className = "prop-modal-overlay";
    this.overlay.addEventListener("mousedown", (event) => {
      if (event.target === this.overlay) {
        this.close();
      }
    });

    const card = document.createElement("form");
    card.className = "prop-modal-card";
    card.addEventListener("submit", (event) => {
      event.preventDefault();
      this.#submitForm();
    });

    const header = document.createElement("div");
    header.className = "prop-modal-header";
    this.titleLabel = document.createElement("span");
    const closeBtn = document.createElement("button");
    closeBtn.type = "button";
    closeBtn.className = "inventory-close-btn";
    closeBtn.textContent = "×";
    closeBtn.addEventListener("click", () => this.close());
    header.append(this.titleLabel, closeBtn);

    const body = document.createElement("div");
    body.className = "prop-modal-body";

    this.sections = {
      collisionProfile: createCollisionSection(),
      interactionProfile: createInteractionSection(),
      signProfile: createSignSection(),
      harvestableProfile: createHarvestableSection(),
      destructibleProfile: createDestructibleSection(),
      containerProfile: createContainerSection(),
      stationProfile: createStationSection(),
      doorProfile: createDoorSection(),
      shrineProfile: createShrineSection(),
    };

    body.append(
        this.#buildIdentityGroup(),
        ...Object.values(this.sections).map((s) => s.element)
    );

    this.errorLine = document.createElement("div");
    this.errorLine.className = "prop-modal-error";
    const footer = document.createElement("div");
    footer.className = "prop-modal-footer";
    const cancelBtn = document.createElement("button");
    cancelBtn.type = "button";
    cancelBtn.className = "prop-modal-btn";
    cancelBtn.textContent = "Cancel";
    cancelBtn.addEventListener("click", () => this.close());
    const saveBtn = document.createElement("button");
    saveBtn.type = "submit";
    saveBtn.className = "prop-modal-btn prop-modal-btn--primary";
    saveBtn.textContent = "Save Prop Definition";
    footer.append(cancelBtn, saveBtn);

    card.append(header, body, this.errorLine, footer);
    this.overlay.appendChild(card);
    document.body.appendChild(this.overlay);
  }

  #buildIdentityGroup() {
    const identityGroup = createGroup("Identity & Visuals");
    this.idInput = createInput("text", "e.g. iron_anvil");
    this.nameInput = createInput("text", "e.g. Iron Anvil");

    const spriteRow = document.createElement("div");
    spriteRow.className = "sprite-palette-active-summary";
    this.previewCanvas = document.createElement("canvas");
    this.previewCanvas.width = 28;
    this.previewCanvas.height = 28;
    this.previewCanvas.className = "sprite-palette-thumb sprite-palette-thumb--small";

    this.spriteInput = createInput("text", "Sprite ID");
    this.spriteInput.addEventListener("input", () => this.#refreshPreview());

    const useBrushBtn = document.createElement("button");
    useBrushBtn.type = "button";
    useBrushBtn.className = "prop-modal-btn";
    useBrushBtn.textContent = "Use Brush Sprite";
    useBrushBtn.addEventListener("click", () => {
      if (this.editorState.brush?.spriteId) {
        this.spriteInput.value = this.editorState.brush.spriteId;
        this.#refreshPreview();
      }
    });
    spriteRow.append(this.previewCanvas, this.spriteInput, useBrushBtn);

    this.widthInput = createInput("number", "16");
    this.heightInput = createInput("number", "16");
    this.anchorSelect = createSelect(["BOTTOM_CENTER", "CENTER", "TOP_LEFT"]);

    identityGroup.append(
        createRow([
          wrapField("Definition ID", this.idInput),
          wrapField("Display Name", this.nameInput),
        ]),
        spriteRow,
        createRow([
          wrapField("Width (px)", this.widthInput),
          wrapField("Height (px)", this.heightInput),
          wrapField("Anchor", this.anchorSelect),
        ])
    );
    return identityGroup;
  }

  #refreshPreview() {
    const spriteId = this.spriteInput.value.trim();
    if (spriteId) {
      this.sprites.renderThumbnail(this.previewCanvas, spriteId, {fallbackColor: "#22c55e"});
    }
  }

  #submitForm() {
    const id = this.idInput.value.trim();
    const displayName = this.nameInput.value.trim();
    const spriteId = this.spriteInput.value.trim();
    if (!id || !displayName || !spriteId) {
      this.errorLine.textContent = "ID, Display Name, and Sprite ID are required.";
      return;
    }

    const sectionList = Object.values(this.sections);
    for (const section of sectionList) {
      const error = section.validate();
      if (error) {
        this.errorLine.textContent = error;
        return;
      }
    }

    const hasBehavior = sectionList.some((s) => s.isBehavior && s.isEnabled());
    const definition = {
      id,
      displayName,
      spriteId,
      renderWidth: Math.max(4, toInt(this.widthInput.value, 16)),
      renderHeight: Math.max(4, toInt(this.heightInput.value, 16)),
      anchor: this.anchorSelect.value,
      collisionProfile: this.sections.collisionProfile.serialize(),
      interactionProfile: (this.sections.interactionProfile.isEnabled() || hasBehavior)
          ? this.sections.interactionProfile.serialize()
          : null,
      signProfile: this.sections.signProfile.serialize(),
      harvestableProfile: this.sections.harvestableProfile.serialize(),
      destructibleProfile: this.sections.destructibleProfile.serialize(),
      containerProfile: this.sections.containerProfile.serialize(),
      stationProfile: this.sections.stationProfile.serialize(),
      doorProfile: this.sections.doorProfile.serialize(),
      shrineProfile: this.sections.shrineProfile.serialize(),
    };

    this.onSaveDefinition?.(definition);
    this.editorState.selectPropDefinition(definition.id);
    this.close();
  }
}
