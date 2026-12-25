import {BUBBLE_FONT, wrapBubbleLines} from "../chat/speechBubbles.js";

const BUBBLE_TEXT_BY_CHANNEL = {
  YELL: "#b91c1c",
};

function srgbChannelToLinear(channel) {
  return channel <= 0.04045
      ? channel / 12.92
      : ((channel + 0.055) / 1.055) ** 2.4;
}

export function resolveBubbleTextColor(packetOrColor, fallbackColorHex) {
  const channelId = typeof packetOrColor === "object" && packetOrColor !== null
      ? packetOrColor.channelId
      : null;
  if (channelId && BUBBLE_TEXT_BY_CHANNEL[channelId]) {
    return BUBBLE_TEXT_BY_CHANNEL[channelId];
  }

  const rawHex = typeof packetOrColor === "string"
      ? packetOrColor
      : packetOrColor?.colorHex ?? fallbackColorHex;

  if (typeof rawHex !== "string") {
    return "#0f172a";
  }
  const normalized = rawHex.trim().replace(/^#/, "");
  if (!/^[0-9a-fA-F]{6}$/.test(normalized)) {
    return "#0f172a";
  }

  const red = srgbChannelToLinear(parseInt(normalized.slice(0, 2), 16) / 255);
  const green = srgbChannelToLinear(parseInt(normalized.slice(2, 4), 16) / 255);
  const blue = srgbChannelToLinear(parseInt(normalized.slice(4, 6), 16) / 255);

  const luminance = 0.2126 * red + 0.7152 * green + 0.0722 * blue;
  return luminance > 0.22 ? "#0f172a" : `#${normalized}`;
}

function drawRoundedRect(context, x, y, width, height, radius) {
  const clampedRadius = Math.min(radius, width / 2, height / 2);
  context.beginPath();
  context.moveTo(x + clampedRadius, y);
  context.arcTo(x + width, y, x + width, y + height, clampedRadius);
  context.arcTo(x + width, y + height, x, y + height, clampedRadius);
  context.arcTo(x, y + height, x, y, clampedRadius);
  context.arcTo(x, y, x + width, y, clampedRadius);
  context.closePath();
}

export class SpeechBubbleRenderer {
  constructor(context) {
    this.context = context;
  }

  render(actors, actorBoundsById, speechBubbles, camera, canvasWidth, nowMs) {
    if (!speechBubbles) {
      return;
    }

    speechBubbles.pruneExpired(nowMs);

    const {context} = this;
    const paddingX = 8;
    const paddingY = 5;
    const lineHeight = 15;
    const tailHeight = 6;
    const cornerRadius = 6;
    const nameClearancePx = 28;
    const maxTextWidth = 180;
    const marginPx = 4;

    const minWorldX = camera.x + marginPx;
    const maxWorldX = camera.x + canvasWidth - marginPx;

    for (const actor of actors) {
      const bubble = speechBubbles.getActiveBubble(actor.id, nowMs);
      if (!bubble) {
        continue;
      }

      const bounds = actorBoundsById.get(actor.id);
      const anchorX = bounds ? bounds.x + bounds.width / 2 : actor.x + actor.width / 2;
      const topY = bounds ? bounds.y : actor.y;

      const lines = wrapBubbleLines(context, bubble.text, maxTextWidth, BUBBLE_FONT);

      context.save();
      context.font = BUBBLE_FONT;

      const widestLine = lines.reduce(
          (maxWidth, line) => Math.max(maxWidth, context.measureText(line).width),
          0
      );

      const boxWidth = Math.min(
          Math.ceil(widestLine + paddingX * 2),
          Math.max(40, maxWorldX - minWorldX)
      );
      const boxHeight = Math.ceil(lines.length * lineHeight + paddingY * 2);

      let boxX = Math.round(anchorX - boxWidth / 2);
      if (boxWidth <= maxWorldX - minWorldX) {
        boxX = Math.max(minWorldX, Math.min(boxX, maxWorldX - boxWidth));
      }
      const boxY = Math.round(topY - nameClearancePx - boxHeight - tailHeight);

      const tailCenterX = Math.max(
          boxX + cornerRadius + 5,
          Math.min(anchorX, boxX + boxWidth - cornerRadius - 5)
      );
      const bubbleCenterX = boxX + boxWidth / 2;

      const fillColor = "rgba(248, 250, 252, 0.8)";
      const outlineColor = "#0f172a";

      context.globalAlpha = bubble.opacity;

      context.fillStyle = fillColor;
      context.strokeStyle = outlineColor;
      context.lineWidth = 2;
      drawRoundedRect(context, boxX, boxY, boxWidth, boxHeight, cornerRadius);
      context.fill();
      context.stroke();

      context.beginPath();
      context.moveTo(tailCenterX - 5, boxY + boxHeight);
      context.lineTo(tailCenterX + 5, boxY + boxHeight);
      context.lineTo(tailCenterX, boxY + boxHeight + tailHeight);
      context.closePath();
      context.fillStyle = fillColor;
      context.fill();
      context.strokeStyle = outlineColor;
      context.lineWidth = 1.5;
      context.stroke();

      context.textAlign = "center";
      context.textBaseline = "middle";
      context.fillStyle = resolveBubbleTextColor(bubble);

      lines.forEach((line, index) => {
        const textY = boxY + paddingY + lineHeight * (index + 0.5);
        context.fillText(line, bubbleCenterX, textY);
      });

      context.restore();
    }
  }
}
