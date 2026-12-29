import {createIngredientRow} from "./recipeIngredientRow.js";

function ensureModalStylesheetLoaded() {
  if (document.getElementById("prop-definition-modal-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "prop-definition-modal-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("../editor/propDefinitionModal.css", import.meta.url).href;
  document.head.appendChild(link);
}

function toInt(value, fallback = 1) {
  const parsed = Number.parseInt(value, 10);
  return Number.isFinite(parsed) ? parsed : fallback;
}

export class RecipeDefinitionModal {
  constructor(spriteRegistry, {onSaveRecipe}) {
    ensureModalStylesheetLoaded();

    this.sprites = spriteRegistry;
    this.onSaveRecipe = onSaveRecipe;
    this.itemCatalog = [];
    this.ingredientRows = [];

    this.#buildDom();
  }

  setItemCatalog(items) {
    this.itemCatalog = Array.isArray(items) ? items : [];
    this.#rebuildOutputOptions();
  }

  open(existingRecipe = null, defaultStation = null) {
    this.errorLine.textContent = "";
    const isEditing = Boolean(existingRecipe);
    this.titleLabel.textContent = isEditing
        ? `EDIT RECIPE: ${existingRecipe.id}`
        : "CREATE NEW RECIPE";

    const firstItemId = this.itemCatalog[0]?.id ?? "";
    const recipe = existingRecipe ?? {
      id: "",
      displayName: "",
      requiredStationType: defaultStation?.stationType ?? "",
      requiredStationTier: defaultStation?.tier ?? 1,
      ingredients: firstItemId ? [{itemId: firstItemId, quantity: 1}] : [],
      outputItemId: firstItemId,
      outputQuantity: 1,
    };

    this.idInput.value = recipe.id ?? "";
    this.idInput.disabled = isEditing;
    this.nameInput.value = recipe.displayName ?? "";
    this.stationTypeInput.value = recipe.requiredStationType ?? "";
    this.stationTierInput.value = String(recipe.requiredStationTier ?? 1);

    this.#rebuildOutputOptions();
    if (recipe.outputItemId) {
      this.outputSelect.value = recipe.outputItemId;
    }
    this.outputQtyInput.value = String(recipe.outputQuantity ?? 1);
    this.#refreshOutputPreview();

    this.ingredientsContainer.innerHTML = "";
    this.ingredientRows = [];
    const initialIngredients = recipe.ingredients?.length
        ? recipe.ingredients
        : (firstItemId ? [{itemId: firstItemId, quantity: 1}] : []);

    for (const ing of initialIngredients) {
      this.#addIngredientRow(ing);
    }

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

    window.addEventListener("keydown", (event) => {
      if (event.code === "Escape" && this.overlay.classList.contains("is-open")) {
        event.stopPropagation();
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

    // 1. Recipe Identity & Station
    const metaGroup = this.#createGroup("Recipe & Station Requirement");
    this.idInput = this.#createInput("text", "e.g. recipe_iron_axe");
    this.nameInput = this.#createInput("text", "e.g. Iron Axe");
    this.stationTypeInput = this.#createInput("text", "Blank = hand-craft");
    this.stationTierInput = this.#createInput("number", "1");

    metaGroup.append(
        this.#createRow([
          this.#wrapField("Recipe ID", this.idInput),
          this.#wrapField("Display Name", this.nameInput),
        ]),
        this.#createRow([
          this.#wrapField("Station Type (Optional)", this.stationTypeInput),
          this.#wrapField("Min Station Tier", this.stationTierInput),
        ])
    );

    // 2. Output Item
    const outputGroup = this.#createGroup("Crafted Output");
    const outputRow = document.createElement("div");
    outputRow.className = "sprite-palette-active-summary";

    this.outputPreview = document.createElement("canvas");
    this.outputPreview.width = 26;
    this.outputPreview.height = 26;
    this.outputPreview.className = "sprite-palette-thumb sprite-palette-thumb--small";

    this.outputSelect = document.createElement("select");
    this.outputSelect.className = "prop-modal-select";
    this.outputSelect.addEventListener("change", () => this.#refreshOutputPreview());

    this.outputQtyInput = this.#createInput("number", "1");
    this.outputQtyInput.min = "1";
    this.outputQtyInput.style.width = "58px";

    outputRow.append(this.outputPreview, this.outputSelect, this.outputQtyInput);
    outputGroup.append(outputRow);

    // 3. Ingredients
    const ingGroup = this.#createGroup("Required Ingredients");
    const addIngBtn = document.createElement("button");
    addIngBtn.type = "button";
    addIngBtn.className = "sprite-palette-link-btn";
    addIngBtn.textContent = "+ Add Ingredient";
    addIngBtn.addEventListener("click", () => this.#addIngredientRow(null));
    ingGroup.querySelector(".prop-modal-group-header").append(addIngBtn);

    this.ingredientsContainer = document.createElement("div");
    ingGroup.append(this.ingredientsContainer);

    body.append(metaGroup, outputGroup, ingGroup);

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
    saveBtn.textContent = "Save Recipe";

    footer.append(cancelBtn, saveBtn);
    card.append(header, body, this.errorLine, footer);
    this.overlay.appendChild(card);
    document.body.appendChild(this.overlay);
  }

  #addIngredientRow(initialIngredient) {
    const rowHandle = createIngredientRow(
        this.sprites,
        this.itemCatalog,
        initialIngredient,
        () => {
          this.ingredientRows = this.ingredientRows.filter((r) => r !== rowHandle);
        }
    );
    this.ingredientRows.push(rowHandle);
    this.ingredientsContainer.appendChild(rowHandle.element);
  }

  #rebuildOutputOptions() {
    if (!this.outputSelect) {
      return;
    }
    const previous = this.outputSelect.value;
    this.outputSelect.innerHTML = "";
    for (const item of this.itemCatalog) {
      const opt = document.createElement("option");
      opt.value = item.id;
      opt.textContent = `${item.displayName} (${item.id})`;
      this.outputSelect.appendChild(opt);
    }
    if (previous) {
      this.outputSelect.value = previous;
    }
  }

  #refreshOutputPreview() {
    const item = this.itemCatalog.find((entry) => entry.id === this.outputSelect.value);
    const spriteId = item?.spriteId ?? this.outputSelect.value;
    if (spriteId) {
      this.sprites.renderThumbnail(this.outputPreview, spriteId, {fallbackColor: "#38bdf8"});
    }
  }

  #createGroup(titleText) {
    const group = document.createElement("div");
    group.className = "prop-modal-group";
    const header = document.createElement("div");
    header.className = "prop-modal-group-header";
    const title = document.createElement("span");
    title.textContent = titleText;
    header.append(title);
    group.appendChild(header);
    return group;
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

  #submitForm() {
    const id = this.idInput.value.trim();
    const displayName = this.nameInput.value.trim();
    const outputItemId = this.outputSelect.value.trim();
    const rawIngredients = this.ingredientRows
        .map((row) => row.getValue())
        .filter(Boolean);

    if (!id || !displayName || !outputItemId) {
      this.errorLine.textContent = "Recipe ID, Display Name, and Output Item are required.";
      return;
    }
    if (rawIngredients.length === 0) {
      this.errorLine.textContent = "Add at least one ingredient.";
      return;
    }

    // Merge duplicate ingredient itemIds cleanly
    const mergedByItemId = new Map();
    for (const ing of rawIngredients) {
      mergedByItemId.set(ing.itemId, (mergedByItemId.get(ing.itemId) ?? 0) + ing.quantity);
    }

    const stationType = this.stationTypeInput.value.trim();
    const recipe = {
      id,
      displayName,
      requiredStationType: stationType ? stationType.toLowerCase() : null,
      requiredStationTier: stationType ? Math.max(1, toInt(this.stationTierInput.value, 1)) : 0,
      ingredients: Array.from(mergedByItemId.entries()).map(([itemId, quantity]) => ({
        itemId,
        quantity,
      })),
      outputItemId,
      outputQuantity: Math.max(1, toInt(this.outputQtyInput.value, 1)),
    };
    this.onSaveRecipe?.(recipe);
    this.close();
  }
}
