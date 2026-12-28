export class ItemTooltip {
  constructor() {
    this.element = document.createElement("div");
    this.element.className = "inventory-floating-tooltip";
    document.body.appendChild(this.element);
  }

  show(cell, item, {actionHint = ""} = {}) {
    if (!item) {
      this.hide();
      return;
    }

    this.element.innerHTML = "";

    const title = document.createElement("div");
    title.className = "inventory-tooltip-title";
    title.textContent =
        item.quantity > 1 ? `${item.displayName} (x${item.quantity})` : item.displayName;

    const meta = document.createElement("div");
    meta.className = "inventory-tooltip-meta";
    const slotText = item.equipmentSlot ? ` • ${item.equipmentSlot}` : "";
    meta.textContent = `${item.type}${slotText}`;

    this.element.append(title, meta);

    if (item.weaponProfile) {
      const stats = document.createElement("div");
      stats.className = "inventory-tooltip-stats";
      const {baseDamage, damageType, range, cooldownMs, specificSkillId} = item.weaponProfile;
      const cooldownSeconds = (cooldownMs / 1000).toFixed(2);
      stats.textContent = `${baseDamage} ${damageType} • ${cooldownSeconds}s • Range ${range}px`;
      this.element.appendChild(stats);

      if (specificSkillId) {
        const skillLine = document.createElement("div");
        skillLine.className = "inventory-tooltip-meta";
        skillLine.textContent = `Skill: ${specificSkillId}`;
        this.element.appendChild(skillLine);
      }
    }

    if (actionHint) {
      const hintLine = document.createElement("div");
      hintLine.className = "inventory-tooltip-action";
      hintLine.textContent = actionHint;
      this.element.appendChild(hintLine);
    }

    this.element.classList.add("is-visible");
    this.#positionNearCell(cell);
  }

  hide() {
    this.element.classList.remove("is-visible");
  }

  #positionNearCell(cell) {
    const slotRect = cell.getBoundingClientRect();
    const tooltipRect = this.element.getBoundingClientRect();
    const margin = 8;

    let left = slotRect.left - tooltipRect.width - margin;
    if (left < margin) {
      left = Math.min(window.innerWidth - tooltipRect.width - margin, slotRect.right + margin);
    }

    const top = Math.max(
        margin,
        Math.min(slotRect.top, window.innerHeight - tooltipRect.height - margin)
    );

    this.element.style.left = `${Math.round(left)}px`;
    this.element.style.top = `${Math.round(top)}px`;
  }
}
