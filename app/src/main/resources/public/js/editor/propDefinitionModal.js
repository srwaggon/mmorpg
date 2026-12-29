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

function toInt(value, fallback = 0) {
  const parsed = Number.parseInt(value, 10);
  return Number.isFinite(parsed) ? parsed : fallback;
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

    const def = existingDefinition ?? {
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

    this.idInput.value = def.id ?? "";
    this.idInput.disabled = isEditing;
    this.nameInput.value = def.displayName ?? "";
    this.spriteInput.value = def.spriteId ?? "";
    this.widthInput.value = def.renderWidth ?? 16;
    this.heightInput.value = def.renderHeight ?? 16;
    this.anchorSelect.value = def.anchor ?? "BOTTOM_CENTER";

    const col = def.collisionProfile;
    this.collisionToggle.checked = Boolean(col);
    this.colOffsetX.value = col?.offsetX ?? -7;
    this.colOffsetY.value = col?.offsetY ?? -10;
    this.colWidth.value = col?.width ?? 14;
    this.colHeight.value = col?.height ?? 10;
    this.colBlocksWalk.checked = col?.blocksWalking ?? true;
    this.colBlocksProj.checked = col?.blocksProjectiles ?? false;

    const inter = def.interactionProfile;
    this.interactionToggle.checked = Boolean(inter);
    this.promptInput.value = inter?.promptLabel ?? "Interact";
    this.requireFacingCheck.checked = inter?.requireFacing ?? true;

    const sign = def.signProfile;
    this.signToggle.checked = Boolean(sign);
    this.signLinesInput.value = (sign?.lines ?? []).join("\n");

    const harv = def.harvestableProfile;
    this.harvestToggle.checked = Boolean(harv);
    this.harvChargesInput.value = harv?.maxCharges ?? 3;
    this.harvToolMode.value = harv?.toolRequirement?.mode ?? "NONE";
    this.harvToolTag.value = harv?.toolRequirement?.requiredTag ?? "";
    this.harvItemId.value = harv?.yields?.[0]?.itemId ?? "healing_salve";
    this.harvMinQty.value = harv?.yields?.[0]?.minQuantity ?? 1;
    this.harvMaxQty.value = harv?.yields?.[0]?.maxQuantity ?? 2;
    this.harvRespawnMs.value = harv?.depletionProfile?.respawnDurationMs ?? 15000;

    const dest = def.destructibleProfile;
    this.destructToggle.checked = Boolean(dest);
    this.destHpInput.value = dest?.maxHitPoints ?? 3;
    this.destItemId.value = dest?.drops?.[0]?.itemId ?? "";
    this.destRespawnMs.value = dest?.depletionProfile?.respawnDurationMs ?? "";

    const cont = def.containerProfile;
    this.containerToggle.checked = Boolean(cont);
    this.contCapacityInput.value = cont?.capacity ?? 10;
    this.contAllowDeposits.checked = cont?.allowDeposits ?? true;

    const stat = def.stationProfile;
    this.stationToggle.checked = Boolean(stat);
    this.stationTypeInput.value = stat?.stationType ?? "forge";
    this.stationTierInput.value = stat?.tier ?? 1;

    this.#syncSectionVisibility();
    this.#refreshPreview();
    this.overlay.classList.add("is-open");
    (isEditing ? this.nameInput : this.idInput).focus();
  }

  close() {
    this.overlay.classList.remove("is-open");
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

    // 1. Identity & Visuals
    const identityGroup = this.#createGroup("Identity & Visuals");
    this.idInput = this.#createInput("text", "e.g. iron_anvil");
    this.nameInput = this.#createInput("text", "e.g. Iron Anvil");
    identityGroup.append(
        this.#createRow([
          this.#wrapField("Definition ID", this.idInput),
          this.#wrapField("Display Name", this.nameInput),
        ])
    );

    const spriteRow = document.createElement("div");
    spriteRow.className = "sprite-palette-active-summary";
    this.previewCanvas = document.createElement("canvas");
    this.previewCanvas.width = 28;
    this.previewCanvas.height = 28;
    this.previewCanvas.className = "sprite-palette-thumb sprite-palette-thumb--small";

    this.spriteInput = this.#createInput("text", "Sprite ID");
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

    this.widthInput = this.#createInput("number", "16");
    this.heightInput = this.#createInput("number", "16");
    this.anchorSelect = this.#createSelect(["BOTTOM_CENTER", "CENTER", "TOP_LEFT"]);
    identityGroup.append(
        spriteRow,
        this.#createRow([
          this.#wrapField("Width (px)", this.widthInput),
          this.#wrapField("Height (px)", this.heightInput),
          this.#wrapField("Anchor", this.anchorSelect),
        ])
    );

    // 2. Collision
    const {group: colGroup, toggle: colToggle, content: colContent} =
        this.#createToggleGroup("Collision Box");
    this.collisionToggle = colToggle;
    this.colOffsetX = this.#createInput("number", "-7");
    this.colOffsetY = this.#createInput("number", "-10");
    this.colWidth = this.#createInput("number", "14");
    this.colHeight = this.#createInput("number", "10");
    this.colBlocksWalk = this.#createCheckbox("Blocks Walking");
    this.colBlocksProj = this.#createCheckbox("Blocks Projectiles");
    colContent.append(
        this.#createRow([
          this.#wrapField("Offset X", this.colOffsetX),
          this.#wrapField("Offset Y", this.colOffsetY),
          this.#wrapField("Width", this.colWidth),
          this.#wrapField("Height", this.colHeight),
        ]),
        this.#createRow([this.colBlocksWalk.label, this.colBlocksProj.label])
    );

    // 3. Interaction
    const {group: interGroup, toggle: interToggle, content: interContent} =
        this.#createToggleGroup("Interactable");
    this.interactionToggle = interToggle;
    this.promptInput = this.#createInput("text", "Interact");
    this.requireFacingCheck = this.#createCheckbox("Require Facing Prop");
    interContent.append(
        this.#createRow([
          this.#wrapField("Prompt Label", this.promptInput),
          this.requireFacingCheck.label,
        ])
    );

    // 4. Sign
    const {group: signGroup, toggle: signToggle, content: signContent} =
        this.#createToggleGroup("Sign Text");
    this.signToggle = signToggle;
    this.signLinesInput = document.createElement("textarea");
    this.signLinesInput.className = "prop-modal-textarea";
    this.signLinesInput.placeholder = "One line per message...";
    signContent.append(this.#wrapField("Sign Lines", this.signLinesInput));

    // 5. Harvestable
    const {group: harvGroup, toggle: harvToggle, content: harvContent} =
        this.#createToggleGroup("Harvestable Resource");
    this.harvestToggle = harvToggle;
    this.harvChargesInput = this.#createInput("number", "3");
    this.harvToolMode = this.#createSelect(["NONE", "OPTIONAL", "REQUIRED"]);
    this.harvToolTag = this.#createInput("text", "e.g. pickaxe");
    this.harvItemId = this.#createInput("text", "e.g. copper_ore");
    this.harvMinQty = this.#createInput("number", "1");
    this.harvMaxQty = this.#createInput("number", "2");
    this.harvRespawnMs = this.#createInput("number", "15000");
    harvContent.append(
        this.#createRow([
          this.#wrapField("Charges", this.harvChargesInput),
          this.#wrapField("Tool Mode", this.harvToolMode),
          this.#wrapField("Tool Tag", this.harvToolTag),
        ]),
        this.#createRow([
          this.#wrapField("Yield Item ID", this.harvItemId),
          this.#wrapField("Min Qty", this.harvMinQty),
          this.#wrapField("Max Qty", this.harvMaxQty),
          this.#wrapField("Respawn (ms)", this.harvRespawnMs),
        ])
    );

    const {group: destGroup, toggle: destToggle, content: destContent} =
        this.#createToggleGroup("Destructible Object");
    this.destructToggle = destToggle;
    this.destHpInput = this.#createInput("number", "3");
    this.destItemId = this.#createInput("text", "Optional drop item ID");
    this.destRespawnMs = this.#createInput("number", "Blank = permanent");
    destContent.append(
        this.#createRow([
          this.#wrapField("Max HP", this.destHpInput),
          this.#wrapField("Drop Item ID", this.destItemId),
          this.#wrapField("Respawn (ms)", this.destRespawnMs),
        ])
    );

    const {group: contGroup, toggle: contToggle, content: contContent} =
        this.#createToggleGroup("Container Storage");
    this.containerToggle = contToggle;
    this.contCapacityInput = this.#createInput("number", "10");
    this.contAllowDeposits = this.#createCheckbox("Allow Player Deposits");
    contContent.append(
        this.#createRow([
          this.#wrapField("Slot Capacity", this.contCapacityInput),
          this.contAllowDeposits.label,
        ])
    );

    const {group: statGroup, toggle: statToggle, content: statContent} =
        this.#createToggleGroup("Crafting Station");
    this.stationToggle = statToggle;
    this.stationTypeInput = this.#createInput("text", "e.g. forge");
    this.stationTierInput = this.#createInput("number", "1");
    statContent.append(
        this.#createRow([
          this.#wrapField("Station Type", this.stationTypeInput),
          this.#wrapField("Tier", this.stationTierInput),
        ])
    );

    body.append(
        identityGroup,
        colGroup,
        interGroup,
        signGroup,
        harvGroup,
        destGroup,
        contGroup,
        statGroup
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

  #createGroup(titleText) {
    const group = document.createElement("div");
    group.className = "prop-modal-group";
    const header = document.createElement("div");
    header.className = "prop-modal-group-header";
    header.textContent = titleText;
    group.appendChild(header);
    return group;
  }

  #createToggleGroup(titleText) {
    const group = document.createElement("div");
    group.className = "prop-modal-group";
    const header = document.createElement("label");
    header.className = "prop-modal-group-header";
    const title = document.createElement("span");
    title.textContent = titleText;
    const toggle = document.createElement("input");
    toggle.type = "checkbox";
    toggle.addEventListener("change", () => this.#syncSectionVisibility());
    header.append(title, toggle);
    const content = document.createElement("div");
    content.style.display = "flex";
    content.style.flexDirection = "column";
    content.style.gap = "6px";
    group.append(header, content);
    this.toggleSections = this.toggleSections ?? [];
    this.toggleSections.push({toggle, content});
    return {group, toggle, content};
  }

  #syncSectionVisibility() {
    for (const {toggle, content} of this.toggleSections ?? []) {
      content.style.display = toggle.checked ? "flex" : "none";
    }
  }

  #createRow(elements) {
    const row = document.createElement("div");
    row.className = "prop-modal-row";
    row.append(...elements);
    return row;
  }

  #wrapField(labelText, inputElement) {
    const wrapper = document.createElement("div");
    wrapper.className = "prop-modal-field";
    const label = document.createElement("label");
    label.textContent = labelText;
    wrapper.append(label, inputElement);
    return wrapper;
  }

  #createInput(type, placeholder) {
    const input = document.createElement("input");
    input.type = type;
    input.className = "prop-modal-input";
    input.placeholder = placeholder;
    return input;
  }

  #createSelect(options) {
    const select = document.createElement("select");
    select.className = "prop-modal-select";
    for (const value of options) {
      const option = document.createElement("option");
      option.value = value;
      option.textContent = value;
      select.appendChild(option);
    }
    return select;
  }

  #createCheckbox(labelText) {
    const label = document.createElement("label");
    label.className = "sprite-palette-control-row";
    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    const span = document.createElement("span");
    span.textContent = labelText;
    label.append(checkbox, span);
    return Object.assign(checkbox, {label});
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
    const hasBehavior = this.signToggle.checked ||
        this.harvestToggle.checked ||
        this.destructToggle.checked ||
        this.containerToggle.checked ||
        this.stationToggle.checked;
    const definition = {
      id,
      displayName,
      spriteId,
      renderWidth: Math.max(4, toInt(this.widthInput.value, 16)),
      renderHeight: Math.max(4, toInt(this.heightInput.value, 16)),
      anchor: this.anchorSelect.value,
      collisionProfile: this.collisionToggle.checked ? {
        offsetX: toInt(this.colOffsetX.value, -7),
        offsetY: toInt(this.colOffsetY.value, -10),
        width: Math.max(1, toInt(this.colWidth.value, 14)),
        height: Math.max(1, toInt(this.colHeight.value, 10)),
        blocksWalking: this.colBlocksWalk.checked,
        blocksProjectiles: this.colBlocksProj.checked,
      } : null,
      interactionProfile: (this.interactionToggle.checked || hasBehavior) ? {
        rangeMode: "ACTOR_REACH",
        extraReachMargin: 0,
        minRange: 0,
        maxRange: 0,
        requireFacing: this.requireFacingCheck.checked,
        promptLabel: this.promptInput.value.trim() || "Interact",
      } : null,
      signProfile: this.signToggle.checked ? {
        lines: this.signLinesInput.value.split("\n").map((l) => l.trim()).filter(Boolean),
        showSpeechBubble: false,
      } : null,
      harvestableProfile: this.harvestToggle.checked ? {
        maxCharges: Math.max(1, toInt(this.harvChargesInput.value, 3)),
        toolRequirement: {
          mode: this.harvToolMode.value,
          location: "EQUIPPED",
          requiredTag: this.harvToolTag.value.trim() || null,
          durabilityCost: this.harvToolMode.value === "NONE" ? 0 : 1,
          enhancementYieldMultiplier: 1.0,
        },
        yields: this.harvItemId.value.trim() ? [{
          itemId: this.harvItemId.value.trim(),
          minQuantity: Math.max(1, toInt(this.harvMinQty.value, 1)),
          maxQuantity: Math.max(1, toInt(this.harvMaxQty.value, 1)),
          dropChance: 1.0,
        }] : [],
        grantDirectlyToInventory: false,
        depletionProfile: {
          mode: "DISAPPEAR",
          blocksWalkingWhenDepleted: false,
          respawnDurationMs: Math.max(1000, toInt(this.harvRespawnMs.value, 15000)),
        },
      } : null,
      destructibleProfile: this.destructToggle.checked ? {
        maxHitPoints: Math.max(1, toInt(this.destHpInput.value, 3)),
        toolRequirement: {
          mode: "NONE",
          location: "EQUIPPED",
          durabilityCost: 0,
          enhancementYieldMultiplier: 1.0,
        },
        drops: this.destItemId.value.trim() ? [{
          itemId: this.destItemId.value.trim(),
          minQuantity: 1,
          maxQuantity: 1,
          dropChance: 1.0,
        }] : [],
        depletionProfile: {
          mode: "DISAPPEAR",
          blocksWalkingWhenDepleted: false,
          respawnDurationMs: this.destRespawnMs.value.trim()
              ? Math.max(1000, toInt(this.destRespawnMs.value, 15000))
              : null,
        },
      } : null,
      containerProfile: this.containerToggle.checked ? {
        capacity: Math.clamp
            ? Math.min(40, Math.max(1, toInt(this.contCapacityInput.value, 10)))
            : Math.min(40, Math.max(1, toInt(this.contCapacityInput.value, 10))),
        allowDeposits: this.contAllowDeposits.checked,
        initialItems: [],
      } : null,
      stationProfile: this.stationToggle.checked ? {
        stationType: this.stationTypeInput.value.trim() || "forge",
        tier: Math.max(1, toInt(this.stationTierInput.value, 1)),
      } : null,
    };
    this.onSaveDefinition?.(definition);
    this.editorState.selectPropDefinition(definition.id);
    this.close();
  }
}
