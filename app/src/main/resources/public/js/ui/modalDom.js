export function ensureModalStylesheetLoaded() {
  if (document.getElementById("shared-modal-stylesheet")) {
    return;
  }
  const link = document.createElement("link");
  link.id = "shared-modal-stylesheet";
  link.rel = "stylesheet";
  link.href = new URL("./modal.css", import.meta.url).href;
  document.head.appendChild(link);
}

export function toInt(value, fallback = 0) {
  const parsed = Number.parseInt(value, 10);
  return Number.isFinite(parsed) ? parsed : fallback;
}

export function clampInt(value, fallback, min, max) {
  return Math.min(max, Math.max(min, toInt(value, fallback)));
}

export function createModalShell({
  submitLabel,
  onSubmit,
  onClose,
  closeOnEscape = false,
}) {
  ensureModalStylesheetLoaded();

  const overlay = document.createElement("div");
  overlay.className = "modal-overlay";

  const close = () => {
    overlay.classList.remove("is-open");
    onClose?.();
  };

  overlay.addEventListener("mousedown", (event) => {
    if (event.target === overlay) {
      close();
    }
  });

  if (closeOnEscape) {
    window.addEventListener("keydown", (event) => {
      if (event.code === "Escape" && overlay.classList.contains("is-open")) {
        event.stopPropagation();
        close();
      }
    });
  }

  const card = document.createElement("form");
  card.className = "modal-card";
  card.addEventListener("submit", (event) => {
    event.preventDefault();
    onSubmit?.();
  });

  const header = document.createElement("div");
  header.className = "modal-header";
  const titleLabel = document.createElement("span");
  const closeBtn = document.createElement("button");
  closeBtn.type = "button";
  closeBtn.className = "modal-close-btn";
  closeBtn.textContent = "×";
  closeBtn.addEventListener("click", close);
  header.append(titleLabel, closeBtn);

  const body = document.createElement("div");
  body.className = "modal-body";

  const errorLine = document.createElement("div");
  errorLine.className = "modal-error";

  const footer = document.createElement("div");
  footer.className = "modal-footer";

  const cancelBtn = document.createElement("button");
  cancelBtn.type = "button";
  cancelBtn.className = "modal-btn";
  cancelBtn.textContent = "Cancel";
  cancelBtn.addEventListener("click", close);

  const saveBtn = document.createElement("button");
  saveBtn.type = "submit";
  saveBtn.className = "modal-btn modal-btn--primary";
  saveBtn.textContent = submitLabel;

  footer.append(cancelBtn, saveBtn);
  card.append(header, body, errorLine, footer);
  overlay.appendChild(card);
  document.body.appendChild(overlay);

  return {
    overlay,
    titleLabel,
    body,
    footer,
    open: () => overlay.classList.add("is-open"),
    close,
    setTitle: (text) => {
      titleLabel.textContent = text;
    },
    setError: (message) => {
      errorLine.textContent = message ?? "";
    },
    clearError: () => {
      errorLine.textContent = "";
    },
  };
}

export function createGroup(titleText, headerAction = null) {
  const group = document.createElement("div");
  group.className = "modal-group";
  const header = document.createElement("div");
  header.className = "modal-group-header";
  const title = document.createElement("span");
  title.textContent = titleText;
  header.append(title);
  if (headerAction) {
    header.append(headerAction);
  }
  group.appendChild(header);
  return group;
}

export function createToggleGroup(titleText, onToggle) {
  const group = document.createElement("div");
  group.className = "modal-group";
  const header = document.createElement("label");
  header.className = "modal-group-header";
  const title = document.createElement("span");
  title.textContent = titleText;
  const toggle = document.createElement("input");
  toggle.type = "checkbox";
  const content = document.createElement("div");
  content.className = "modal-group-content";

  const sync = () => {
    content.style.display = toggle.checked ? "flex" : "none";
    onToggle?.(toggle.checked);
  };
  toggle.addEventListener("change", sync);

  header.append(title, toggle);
  group.append(header, content);
  return {group, toggle, content, sync};
}

export function createRow(elements) {
  const row = document.createElement("div");
  row.className = "modal-row";
  row.append(...elements);
  return row;
}

export function wrapField(labelText, inputElement) {
  const wrapper = document.createElement("div");
  wrapper.className = "modal-field";
  const label = document.createElement("label");
  label.textContent = labelText;
  wrapper.append(label, inputElement);
  return wrapper;
}

export function createInput(type, placeholder) {
  const input = document.createElement("input");
  input.type = type;
  input.className = "modal-input";
  input.placeholder = placeholder;
  return input;
}

export function createTextarea(placeholder) {
  const textarea = document.createElement("textarea");
  textarea.className = "modal-textarea";
  textarea.placeholder = placeholder;
  return textarea;
}

export function createSelect(options) {
  const select = document.createElement("select");
  select.className = "modal-select";
  for (const value of options) {
    const option = document.createElement("option");
    option.value = value;
    option.textContent = value;
    select.appendChild(option);
  }
  return select;
}

export function createCheckbox(labelText) {
  const label = document.createElement("label");
  label.className = "modal-checkbox-row";
  const checkbox = document.createElement("input");
  checkbox.type = "checkbox";
  const span = document.createElement("span");
  span.textContent = labelText;
  label.append(checkbox, span);
  return Object.assign(checkbox, {label});
}
