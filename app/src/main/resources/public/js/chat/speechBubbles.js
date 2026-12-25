const MIN_DURATION_MS = 5000;
const MAX_DURATION_MS = 10_000;
const BASE_DURATION_MS = 1800;
const MS_PER_CHAR = 40;
const FADE_DURATION_MS = 800;
const MAX_CHARS = 140;
const MAX_LINES = 3;

export class SpeechBubbleStore {
  constructor({
    baseDurationMs = BASE_DURATION_MS,
    msPerChar = MS_PER_CHAR,
    minDurationMs = MIN_DURATION_MS,
    maxDurationMs = MAX_DURATION_MS,
    fadeDurationMs = FADE_DURATION_MS,
  } = {}) {
    this.durationConfig = {baseDurationMs, msPerChar, minDurationMs, maxDurationMs};
    this.fadeDurationMs = fadeDurationMs;
    this.bubblesByActorId = new Map();
  }

  upsertFromChatPacket(packet, nowMs = performance.now()) {
    if (!packet || !packet.showSpeechBubble || !packet.senderId) {
      return;
    }
    const rawText = String(packet.text ?? "").trim();
    if (!rawText) {
      return;
    }

    const clampedText = rawText.length > MAX_CHARS
        ? `${rawText.slice(0, MAX_CHARS - 1).trimEnd()}…`
        : rawText;

    const durationMs = computeBubbleDurationMs(clampedText, this.durationConfig);

    this.bubblesByActorId.set(packet.senderId, {
      senderId: packet.senderId,
      senderName: packet.senderName ?? "",
      channelId: packet.channelId,
      text: clampedText,
      colorHex: packet.colorHex ?? "#FFFFFF",
      createdAtMs: nowMs,
      expiresAtMs: nowMs + durationMs,
      durationMs,
    });
  }

  removeActor(actorId) {
    this.bubblesByActorId.delete(actorId);
  }

  clear() {
    this.bubblesByActorId.clear();
  }

  pruneExpired(nowMs = performance.now()) {
    for (const [actorId, bubble] of this.bubblesByActorId.entries()) {
      if (nowMs >= bubble.expiresAtMs) {
        this.bubblesByActorId.delete(actorId);
      }
    }
  }

  getActiveBubble(actorId, nowMs = performance.now()) {
    const bubble = this.bubblesByActorId.get(actorId);
    if (!bubble) {
      return null;
    }
    if (nowMs >= bubble.expiresAtMs) {
      this.bubblesByActorId.delete(actorId);
      return null;
    }
    const remainingMs = bubble.expiresAtMs - nowMs;
        const effectiveFadeMs = Math.min(this.fadeDurationMs, (bubble.durationMs ?? MIN_DURATION_MS) * 0.35);
        const opacity = remainingMs < effectiveFadeMs
            ? Math.max(0, remainingMs / effectiveFadeMs)
        : 1;
    return {...bubble, opacity};
  }
}

export const BUBBLE_FONT = "600 12px monospace";

export function wrapBubbleLines(context, text, maxLineWidth, font = BUBBLE_FONT) {
  context.save();
  context.font = font;

  const words = text.split(/\s+/);
  const lines = [];
  let currentLine = "";

  for (const word of words) {
    const candidate = currentLine ? `${currentLine} ${word}` : word;
    if (context.measureText(candidate).width <= maxLineWidth || !currentLine) {
      currentLine = candidate;
    } else {
      lines.push(currentLine);
      currentLine = word;
      if (lines.length === MAX_LINES) {
        break;
      }
    }
  }

  if (currentLine && lines.length < MAX_LINES) {
    lines.push(currentLine);
  } else if (lines.length === MAX_LINES && words.length > 0) {
    const lastIndex = MAX_LINES - 1;
    lines[lastIndex] = `${lines[lastIndex].replace(/…$/, "")}…`;
  }

  context.restore();
  return lines;
}

export function computeBubbleDurationMs(
    text,
    {
      baseDurationMs = BASE_DURATION_MS,
      msPerChar = MS_PER_CHAR,
      minDurationMs = MIN_DURATION_MS,
      maxDurationMs = MAX_DURATION_MS,
    } = {}
) {
  const length = String(text ?? "").trim().length;
  const rawDuration = baseDurationMs + length * msPerChar;
  return Math.min(maxDurationMs, Math.max(minDurationMs, rawDuration));
}
