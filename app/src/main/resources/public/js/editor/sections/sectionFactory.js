import {createToggleGroup} from "../../ui/modalDom.js";

export function makeToggleSection(titleText, isBehavior, buildFields) {
  const {group, toggle, content, sync} = createToggleGroup(titleText);
  const api = buildFields(content);
  return {
    element: group,
    isBehavior,
    isEnabled: () => toggle.checked,
    load(def) {
      const extracted = api.extract(def);
      toggle.checked = Boolean(extracted);
      api.populate(extracted);
      sync();
    },
    validate() {
      return toggle.checked ? (api.validate?.() ?? null) : null;
    },
    serialize() {
      return toggle.checked ? api.serialize() : null;
    },
  };
}
