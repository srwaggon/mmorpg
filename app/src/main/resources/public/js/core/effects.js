export class EffectManager {
  constructor() {
    this.slashes = [];
    this.floatingTexts = [];
  }

  ingest(events, now = performance.now()) {
    for (const event of events) {
      if (event.kind === "SLASH") {
        this.slashes.push(
            {
              x: event.x,
              y: event.y,
              radius: event.radius,
              angle: event.angle,
              expiresAt: now + 140
            });
      } else if (event.kind === "DAMAGE") {
        this.floatingTexts.push(
            {
              x: event.x,
              y: event.y - 8,
              text: `-${event.amount}`,
              color: "#ff8383",
              expiresAt: now + 2000
            });
      } else if (event.kind === "PARRY") {
        this.floatingTexts.push(
            {
              x: event.x,
              y: event.y - 22,
              text: "PARRY!",
              color: "#fbbf24",
              expiresAt: now + 1400
            });
      } else if (event.kind === "BLOCK") {
        this.floatingTexts.push(
            {
              x: event.x,
              y: event.y - 22,
              text: "BLOCK",
              color: "#93c5fd",
              expiresAt: now + 1200
            });
      }
    }
  }

  update(now = performance.now()) {
    this.slashes = this.slashes.filter(s => now < s.expiresAt);
    this.floatingTexts = this.floatingTexts.filter(ft => {
      ft.y -= 0.5;
      return now < ft.expiresAt;
    });
  }

  clear() {
    this.slashes = [];
    this.floatingTexts = [];
  }
}
