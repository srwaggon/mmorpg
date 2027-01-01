package com.github.srwaggon.mmorpg.effect;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public record StatusEffectDefinition(
    String id,
    String displayName,
    @Nullable String iconSpriteId,
    StackPolicy stackPolicy,
    int maxStacks,
    long tickIntervalMs,
    List<Effect> periodicEffects,
    StatModifier statModifier
) {

  public enum StackPolicy {
    REFRESH_DURATION,
    STACK_INTENSITY,
    IGNORE_IF_PRESENT
  }

  public StatusEffectDefinition {
    Objects.requireNonNull(id, "id must not be null");
    displayName = displayName != null ? displayName : id;
    stackPolicy = stackPolicy != null ? stackPolicy : StackPolicy.REFRESH_DURATION;
    maxStacks = Math.max(1, maxStacks);
    tickIntervalMs = Math.max(0L, tickIntervalMs);
    periodicEffects = periodicEffects == null ? List.of() : List.copyOf(periodicEffects);
    statModifier = statModifier != null ? statModifier : StatModifier.NONE;
  }

  public boolean hasPeriodicTicks() {
    return tickIntervalMs > 0L && !periodicEffects.isEmpty();
  }
}
