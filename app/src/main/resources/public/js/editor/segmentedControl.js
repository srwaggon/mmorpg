export function createSegmentedControl({options, onSelect}) {
  const container = document.createElement("div");
  container.className = "sprite-palette-segmented";

  const buttonsByValue = new Map();

  for (const {value, label, title} of options) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "sprite-palette-segment-btn";
    button.textContent = label;
    if (title) {
      button.title = title;
    }

    button.addEventListener("click", () => {
      onSelect(value);
      button.blur();
    });

    buttonsByValue.set(value, button);
    container.appendChild(button);
  }

  function setValue(activeValue) {
    for (const [value, button] of buttonsByValue.entries()) {
      button.classList.toggle("is-active", value === activeValue);
    }
  }

  return {element: container, setValue};
}
