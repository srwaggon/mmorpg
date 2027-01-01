import {ACTION_CATALOG, formatKeyCodeLabel} from "./keybindStore.js";

export class KeybindModal {
  constructor(keybindStore) {
    this.keybindStore = keybindStore;
    this.capturingActionId = null;

    this.#buildDom();
    this.#bindCaptureListener();
    this.keybindStore.subscribe(() => {
      if (this.overlay.classList.contains("is-open")) {
        this.render();
      }
    });
  }

  open() {
    this.capturingActionId = null;
    this.overlay.classList.add("is-open");
    this.render();
  }

  close() {
    this.capturingActionId = null;
    this.overlay.classList.remove("is-open");
  }

  render() {
    const conflicts = this.keybindStore.getConflictingCodes();
    this.rowsContainer.innerHTML = "";

    for (const action of ACTION_CATALOG) {
      const row = document.createElement("div");
      row.className = "keybind-row";

      const label = document.createElement("span");
      label.textContent = `${action.label}`;

      const chips = document.createElement("div");
      chips.className = "keybind-chips";

      for (const code of this.keybindStore.getKeysForAction(action.id)) {
        const chip = document.createElement("span");
        chip.className = "keybind-chip";
        if (conflicts.has(code)) {
          chip.classList.add("is-conflict");
          chip.title = "Bound to multiple actions";
        }

        const text = document.createElement("span");
        text.textContent = formatKeyCodeLabel(code);

        const removeBtn = document.createElement("button");
        removeBtn.type = "button";
        removeBtn.className = "keybind-chip-remove";
        removeBtn.textContent = "×";
        removeBtn.addEventListener("click", () => {
          this.keybindStore.removeKey(action.id, code);
        });

        chip.append(text, removeBtn);
        chips.appendChild(chip);
      }

      const addBtn = document.createElement("button");
      addBtn.type = "button";
      addBtn.className = "action-bar-btn";
      addBtn.textContent = this.capturingActionId === action.id ? "Press key..." : "+ Key";
      addBtn.addEventListener("click", () => {
        this.capturingActionId = this.capturingActionId === action.id ? null : action.id;
        this.render();
      });

      chips.appendChild(addBtn);
      row.append(label, chips);
      this.rowsContainer.appendChild(row);
    }
  }

  #buildDom() {
    this.overlay = document.createElement("div");
    this.overlay.className = "keybind-overlay";

    const modal = document.createElement("div");
    modal.className = "keybind-modal";

    const header = document.createElement("div");
    header.className = "inventory-header";

    const title = document.createElement("span");
    title.textContent = "KEYBINDS (MULTI-KEY & CONFLICTS ALLOWED)";

    const closeBtn = document.createElement("button");
    closeBtn.type = "button";
    closeBtn.className = "inventory-close-btn";
    closeBtn.textContent = "×";
    closeBtn.addEventListener("click", () => this.close());

    header.append(title, closeBtn);

    this.rowsContainer = document.createElement("div");
    this.rowsContainer.className = "keybind-rows";

    const footer = document.createElement("div");
    footer.style.display = "flex";
    footer.style.justifyContent = "space-between";
    footer.style.alignItems = "center";

    const hint = document.createElement("span");
    hint.className = "inventory-hint";
    hint.textContent = "Gold keys are bound to multiple actions.";

    const resetBtn = document.createElement("button");
    resetBtn.type = "button";
    resetBtn.className = "action-bar-btn";
    resetBtn.textContent = "Reset Defaults";
    resetBtn.addEventListener("click", () => this.keybindStore.resetDefaults());

    footer.append(hint, resetBtn);
    modal.append(header, this.rowsContainer, footer);
    this.overlay.appendChild(modal);
    document.body.appendChild(this.overlay);
  }

  #bindCaptureListener() {
    window.addEventListener("keydown", (event) => {
      if (!this.capturingActionId) return;
      event.preventDefault();
      event.stopPropagation();

      if (event.code !== "Escape") {
        this.keybindStore.addKey(this.capturingActionId, event.code);
      }
      this.capturingActionId = null;
      this.render();
    }, true);
  }
}
