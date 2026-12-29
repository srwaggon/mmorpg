export function createIngredientRow(spriteRegistry, itemCatalog, initialIngredient, onRemove) {
  const row = document.createElement("div");
  row.className = "sprite-palette-active-summary";
  row.style.marginTop = "4px";

  const previewCanvas = document.createElement("canvas");
  previewCanvas.width = 22;
  previewCanvas.height = 22;
  previewCanvas.className = "sprite-palette-thumb sprite-palette-thumb--small";

  const itemSelect = document.createElement("select");
  itemSelect.className = "prop-modal-select";
  for (const item of itemCatalog) {
    const opt = document.createElement("option");
    opt.value = item.id;
    opt.textContent = `${item.displayName} (${item.id})`;
    itemSelect.appendChild(opt);
  }
  if (initialIngredient?.itemId) {
    itemSelect.value = initialIngredient.itemId;
  }

  const qtyInput = document.createElement("input");
  qtyInput.type = "number";
  qtyInput.min = "1";
  qtyInput.className = "prop-modal-input";
  qtyInput.style.width = "54px";
  qtyInput.value = String(initialIngredient?.quantity ?? 1);

  const removeBtn = document.createElement("button");
  removeBtn.type = "button";
  removeBtn.className = "inventory-close-btn";
  removeBtn.textContent = "×";
  removeBtn.title = "Remove ingredient";
  removeBtn.addEventListener("click", () => {
    row.remove();
    onRemove?.();
  });

  const refreshIcon = () => {
    const item = itemCatalog.find((entry) => entry.id === itemSelect.value);
    const spriteId = item?.spriteId ?? itemSelect.value;
    if (spriteId) {
      spriteRegistry.renderThumbnail(previewCanvas, spriteId, {fallbackColor: "#38bdf8"});
    }
  };

  itemSelect.addEventListener("change", refreshIcon);
  refreshIcon();

  row.append(previewCanvas, itemSelect, qtyInput, removeBtn);

  return {
    element: row,
    getValue() {
      const itemId = itemSelect.value.trim();
      const quantity = Math.max(1, Number.parseInt(qtyInput.value, 10) || 1);
      return itemId ? {itemId, quantity} : null;
    },
  };
}
