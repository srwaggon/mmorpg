export function toInt(value, fallback = 0) {
  const parsed = Number.parseInt(value, 10);
  return Number.isFinite(parsed) ? parsed : fallback;
}

export function clampInt(value, fallback, min, max) {
  return Math.min(max, Math.max(min, toInt(value, fallback)));
}

export function createGroup(titleText) {
  const group = document.createElement("div");
  group.className = "prop-modal-group";
  const header = document.createElement("div");
  header.className = "prop-modal-group-header";
  header.textContent = titleText;
  group.appendChild(header);
  return group;
}

export function createToggleGroup(titleText, onToggle) {
  const group = document.createElement("div");
  group.className = "prop-modal-group";
  const header = document.createElement("label");
  header.className = "prop-modal-group-header";
  const title = document.createElement("span");
  title.textContent = titleText;
  const toggle = document.createElement("input");
  toggle.type = "checkbox";
  const content = document.createElement("div");
  content.style.display = "flex";
  content.style.flexDirection = "column";
  content.style.gap = "6px";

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
  row.className = "prop-modal-row";
  row.append(...elements);
  return row;
}

export function wrapField(labelText, inputElement) {
  const wrapper = document.createElement("div");
  wrapper.className = "prop-modal-field";
  const label = document.createElement("label");
  label.textContent = labelText;
  wrapper.append(label, inputElement);
  return wrapper;
}

export function createInput(type, placeholder) {
  const input = document.createElement("input");
  input.type = type;
  input.className = "prop-modal-input";
  input.placeholder = placeholder;
  return input;
}

export function createSelect(options) {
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

export function createCheckbox(labelText) {
  const label = document.createElement("label");
  label.className = "sprite-palette-control-row";
  const checkbox = document.createElement("input");
  checkbox.type = "checkbox";
  const span = document.createElement("span");
  span.textContent = labelText;
  label.append(checkbox, span);
  return Object.assign(checkbox, {label});
}
