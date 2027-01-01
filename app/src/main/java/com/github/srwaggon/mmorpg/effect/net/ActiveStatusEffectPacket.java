package com.github.srwaggon.mmorpg.effect.net;

import com.github.srwaggon.mmorpg.effect.ActiveStatusEffect;
import org.jspecify.annotations.Nullable;

public record ActiveStatusEffectPacket(
    String id,
    String displayName,
    @Nullable String iconSpriteId,
    int stacks,
    long remainingMs
) {
  public static ActiveStatusEffectPacket from(ActiveStatusEffect effect, long nowMs) {
    return new ActiveStatusEffectPacket(
        effect.definition().id(),
        effect.definition().displayName(),
        effect.definition().iconSpriteId(),
        effect.stacks(),
        Math.max(0L, effect.expiresAtMs() - nowMs)
    );
  }
}
