import {
  createGroup,
  createInput,
  createModalShell,
  createRow,
  createSelect,
  toInt,
  wrapField,
} from "../ui/modalDom.js";
import {
  createCollisionSection,
  createContainerSection,
  createDestructibleSection,
  createDoorSection,
  createHarvestableSection,
  createInteractionSection,
  createLockSection,
  createShrineSection,
  createSignSection,
  createStationSection,
  createTriggerSection
} from "./sections/index.js";

export class PropDefinitionModal {
  constructor(
      spriteRegistry,
      editorState,
      {
        onSaveDefinition,
        onDeleteDefinition,
      }) {
    this.sprites = spriteRegistry;
    this.editorState = editorState;
    this.onSaveDefinition = onSaveDefinition;
    this.onDeleteDefinition = onDeleteDefinition;

    this.#buildDom();
  }

  open(existingDefinition = null) {
    this.modal.clearError();
    const isEditing = Boolean(existingDefinition);
    this.editingDefinitionId = isEditing ? existingDefinition.id : null;
    this.deleteBtn.hidden = !isEditing;
    this.modal.setTitle(isEditing
        ? `EDIT PROP: ${existingDefinition.id}`
        : "CREATE NEW PROP DEFINITION");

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
    this.modal.open();
    (isEditing ? this.nameInput : this.idInput).focus();
  }

  openClone(templateDefinition) {
    if (!templateDefinition) {
      this.open();
      return;
    }
    this.open({
      ...templateDefinition,
      id: `${templateDefinition.id}_copy`,
      displayName: `${templateDefinition.displayName} (Copy)`,
    });
    this.editingDefinitionId = null;
    this.idInput.disabled = false;
    this.deleteBtn.hidden = true;
    this.modal.setTitle(`CLONE PROP: ${templateDefinition.id}`);
    this.idInput.focus();
    this.idInput.select();
  }

  close() {
    this.modal.close();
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
    this.modal = createModalShell({
      submitLabel: "Save Prop Definition",
      onSubmit: () => this.#submitForm(),
    });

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
      triggerProfile: createTriggerSection(),
      lockProfile: createLockSection()
    };

    this.#buildModalFooter();

    this.modal.body.append(
        this.#buildIdentityGroup(),
        ...Object.values(this.sections).map((s) => s.element)
    );
  }

  #buildModalFooter() {
    this.deleteBtn = document.createElement("button");
    this.deleteBtn.type = "button";
    this.deleteBtn.className = "modal-btn";
    this.deleteBtn.style.marginRight = "auto";
    this.deleteBtn.style.color = "#f87171";
    this.deleteBtn.style.borderColor = "rgba(248, 113, 113, 0.5)";
    this.deleteBtn.textContent = "Delete";
    this.deleteBtn.addEventListener("click", () => {
      if (!this.editingDefinitionId) {
        return;
      }
      if (window.confirm(
          `Delete prop definition "${this.editingDefinitionId}" and remove all instances from maps?`)) {
        this.onDeleteDefinition?.(this.editingDefinitionId);
        this.close();
      }
    });
    this.modal.footer.prepend(this.deleteBtn);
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
    useBrushBtn.className = "modal-btn";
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
      this.modal.setError("ID, Display Name, and Sprite ID are required.");
      return;
    }

    const sectionList = Object.values(this.sections);
    for (const section of sectionList) {
      const error = section.validate();
      if (error) {
        this.modal.setError(error);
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
      triggerProfile: this.sections.triggerProfile.serialize(),
      lockProfile: this.sections.lockProfile.serialize(),
    };

    this.onSaveDefinition?.(definition);
    this.editorState.selectPropDefinition(definition.id);
    this.close();
  }
}
