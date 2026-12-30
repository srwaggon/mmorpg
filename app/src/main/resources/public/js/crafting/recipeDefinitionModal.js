import {
  createGroup,
  createInput,
  createModalShell,
  createRow,
  toInt,
  wrapField,
} from "../ui/modalDom.js";
import {createIngredientRow} from "./recipeIngredientRow.js";

export class RecipeDefinitionModal {
  constructor(spriteRegistry, {onSaveRecipe}) {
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
    this.modal.clearError();
    const isEditing = Boolean(existingRecipe);
    this.modal.setTitle(isEditing
        ? `EDIT RECIPE: ${existingRecipe.id}`
        : "CREATE NEW RECIPE");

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

    this.modal.open();
    (isEditing ? this.nameInput : this.idInput).focus();
  }

  close() {
    this.modal.close();
  }

  #buildDom() {
    this.modal = createModalShell({
      submitLabel: "Save Recipe",
      onSubmit: () => this.#submitForm(),
      closeOnEscape: true,
    });

    // 1. Recipe Identity & Station
    const metaGroup = createGroup("Recipe & Station Requirement");
    this.idInput = createInput("text", "e.g. recipe_iron_axe");
    this.nameInput = createInput("text", "e.g. Iron Axe");
    this.stationTypeInput = createInput("text", "Blank = hand-craft");
    this.stationTierInput = createInput("number", "1");

    metaGroup.append(
        createRow([
          wrapField("Recipe ID", this.idInput),
          wrapField("Display Name", this.nameInput),
        ]),
        createRow([
          wrapField("Station Type (Optional)", this.stationTypeInput),
          wrapField("Min Station Tier", this.stationTierInput),
        ])
    );

    // 2. Output Item
    const outputGroup = createGroup("Crafted Output");
    const outputRow = document.createElement("div");
    outputRow.className = "sprite-palette-active-summary";

    this.outputPreview = document.createElement("canvas");
    this.outputPreview.width = 26;
    this.outputPreview.height = 26;
    this.outputPreview.className = "sprite-palette-thumb sprite-palette-thumb--small";

    this.outputSelect = document.createElement("select");
    this.outputSelect.className = "modal-select";
    this.outputSelect.addEventListener("change", () => this.#refreshOutputPreview());

    this.outputQtyInput = createInput("number", "1");
    this.outputQtyInput.min = "1";
    this.outputQtyInput.style.width = "58px";

    outputRow.append(this.outputPreview, this.outputSelect, this.outputQtyInput);
    outputGroup.append(outputRow);

    // 3. Ingredients
    const addIngBtn = document.createElement("button");
    addIngBtn.type = "button";
    addIngBtn.className = "sprite-palette-link-btn";
    addIngBtn.textContent = "+ Add Ingredient";
    addIngBtn.addEventListener("click", () => this.#addIngredientRow(null));

    const ingGroup = createGroup("Required Ingredients", addIngBtn);
    this.ingredientsContainer = document.createElement("div");
    ingGroup.append(this.ingredientsContainer);

    this.modal.body.append(metaGroup, outputGroup, ingGroup);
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

  #submitForm() {
    const id = this.idInput.value.trim();
    const displayName = this.nameInput.value.trim();
    const outputItemId = this.outputSelect.value.trim();
    const rawIngredients = this.ingredientRows
        .map((row) => row.getValue())
        .filter(Boolean);

    if (!id || !displayName || !outputItemId) {
      this.modal.setError("Recipe ID, Display Name, and Output Item are required.");
      return;
    }
    if (rawIngredients.length === 0) {
      this.modal.setError("Add at least one ingredient.");
      return;
    }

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
