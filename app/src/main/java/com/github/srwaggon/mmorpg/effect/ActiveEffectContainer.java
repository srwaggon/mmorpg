package com.github.srwaggon.mmorpg.effect;


import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ActiveEffectContainer {

  private final Map<String, ActiveStatusEffect> activeById = new LinkedHashMap<>();

  public void apply(
      StatusEffectDefinition definition,
      @Nullable String sourceActorId,
      long appliedAtMs,
      long durationMs
  ) {
    ActiveStatusEffect existing = activeById.get(definition.id());
    if (existing != null) {
      existing.reapply(sourceActorId, appliedAtMs, durationMs);
    } else {
      activeById.put(
          definition.id(),
          new ActiveStatusEffect(definition, sourceActorId, appliedAtMs, durationMs)
      );
    }
  }

  public Collection<ActiveStatusEffect> all() {
    return List.copyOf(activeById.values());
  }

  public boolean isEmpty() {
    return activeById.isEmpty();
  }

  public void clear() {
    activeById.clear();
  }

  public void removeExpired(long nowMs) {
    activeById.values().removeIf(effect -> effect.isExpired(nowMs));
  }

  public List<ActiveStatusEffect> advanceReadyTicks(long nowMs) {
    if (activeById.isEmpty()) {
      return List.of();
    }
    List<ActiveStatusEffect> ready = new ArrayList<>();
    for (ActiveStatusEffect effect : activeById.values()) {
      while (effect.isTickReady(nowMs)) {
        ready.add(effect);
        effect.advanceTick();
      }
    }
    return ready;
  }

  public float moveSpeedMultiplier() {
    float multiplier = 1.0f;
    for (ActiveStatusEffect effect : activeById.values()) {
      multiplier *= effect.definition().statModifier().moveSpeedMultiplier();
    }
    return multiplier;
  }

  public float attackCooldownMultiplier() {
    float multiplier = 1.0f;
    for (ActiveStatusEffect effect : activeById.values()) {
      multiplier *= effect.definition().statModifier().attackCooldownMultiplier();
    }
    return multiplier;
  }

  public int bonusDeflection(DamageType damageType) {
    int bonus = 0;
    for (ActiveStatusEffect effect : activeById.values()) {
      bonus += effect.definition().statModifier().deflectionBonusFor(damageType, effect.stacks());
    }
    return bonus;
  }

  public int bonusResistance(DamageType damageType) {
    int bonus = 0;
    for (ActiveStatusEffect effect : activeById.values()) {
      bonus += effect.definition().statModifier().resistanceBonusFor(damageType, effect.stacks());
    }
    return bonus;
  }

  public int bonusReduction(DamageType damageType) {
    int bonus = 0;
    for (ActiveStatusEffect effect : activeById.values()) {
      bonus += effect.definition().statModifier().reductionBonusFor(damageType, effect.stacks());
    }
    return bonus;
  }
}
