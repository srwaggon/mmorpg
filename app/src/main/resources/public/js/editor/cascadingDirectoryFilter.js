export function splitPathSegments(rawPath, {stripPrefix = "", excludeFileName = false} = {}) {
  if (!rawPath) {
    return [];
  }
  const normalized = rawPath.replace(/\\/g, "/");
  const withoutPrefix = stripPrefix && normalized.startsWith(stripPrefix)
      ? normalized.slice(stripPrefix.length)
      : normalized;
  const parts = withoutPrefix.split("/").filter(Boolean);
  if (excludeFileName) {
    return parts.length > 1 ? parts.slice(0, -1) : [];
  }
  return parts;
}

export function matchesSegmentPrefix(segments, prefixSegments) {
  if (prefixSegments.length > segments.length) {
    return false;
  }
  for (let index = 0; index < prefixSegments.length; index++) {
    if (segments[index] !== prefixSegments[index]) {
      return false;
    }
  }
  return true;
}

export class CascadingDirectoryFilter {
  constructor({onChange} = {}) {
    this.onChange = onChange ?? (() => {});
    this.allSegmentLists = [];
    this.selectedSegments = [];

    this.root = document.createElement("div");
    this.root.className = "sprite-palette-section";
  }

  get element() {
    return this.root;
  }

  get hasActiveFilter() {
    return this.selectedSegments.length > 0;
  }

  setItems(items, getSegments) {
    this.allSegmentLists = items.map((item) => getSegments(item) ?? []);
    this.selectedSegments = [];
    this.#renderSelects();
  }

  matches(segments) {
    return matchesSegmentPrefix(segments ?? [], this.selectedSegments);
  }

  reset() {
    if (!this.hasActiveFilter) {
      return;
    }
    this.selectedSegments = [];
    this.#renderSelects();
    this.onChange(this.selectedSegments);
  }

  #collectChildFoldersAtDepth(prefixSegments) {
    const depth = prefixSegments.length;
    const folderNames = new Set();

    for (const segments of this.allSegmentLists) {
      if (segments.length > depth && matchesSegmentPrefix(segments, prefixSegments)) {
        folderNames.add(segments[depth]);
      }
    }

    return Array.from(folderNames).sort((first, second) => first.localeCompare(second));
  }

  #renderSelects() {
    this.root.innerHTML = "";

    for (let depth = 0; depth <= this.selectedSegments.length; depth++) {
      const prefixSegments = this.selectedSegments.slice(0, depth);
      const childFolders = this.#collectChildFoldersAtDepth(prefixSegments);

      if (childFolders.length === 0) {
        break;
      }

      const select = document.createElement("select");
      select.className = "sprite-palette-select";

      const allOption = document.createElement("option");
      allOption.value = "";
      allOption.textContent = depth === 0
          ? "All Folders"
          : `All in ${prefixSegments[depth - 1]}`;
      select.appendChild(allOption);

      for (const folderName of childFolders) {
        const option = document.createElement("option");
        option.value = folderName;
        option.textContent = folderName;
        select.appendChild(option);
      }

      select.value = this.selectedSegments[depth] ?? "";
      select.addEventListener("change", () => {
        const chosenFolder = select.value;
        this.selectedSegments = chosenFolder
            ? [...this.selectedSegments.slice(0, depth), chosenFolder]
            : this.selectedSegments.slice(0, depth);
        this.#renderSelects();
        this.onChange(this.selectedSegments);
        select.blur();
      });

      this.root.appendChild(select);
    }
  }
}
