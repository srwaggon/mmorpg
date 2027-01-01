package com.github.srwaggon.mmorpg.effect;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class ActiveStatusEffect {

  private final StatusEffectDefinition definition;
  private @Nullable String sourceActorId;
  private long expiresAtMs;
  private long nextTickAtMs;
  private int stacks;

  public ActiveStatusEffect(
      StatusEffectDefinition definition,
      @Nullable String sourceActorId,
      long appliedAtMs,
      long durationMs
  ) {
    this.definition = Objects.requireNonNull(definition);
    this.sourceActorId = sourceActorId;
    this.expiresAtMs = appliedAtMs + Math.max(0L, durationMs);
    this.nextTickAtMs = definition.hasPeriodicTicks()
        ? appliedAtMs + definition.tickIntervalMs()
        : Long.MAX_VALUE;
    this.stacks = 1;
  }

  public StatusEffectDefinition definition() {
    return definition;
  }

  public @Nullable String sourceActorId() {
    return sourceActorId;
  }

  public long expiresAtMs() {
    return expiresAtMs;
  }

  public int stacks() {
    return stacks;
  }

  public boolean isExpired(long nowMs) {
    return nowMs >= expiresAtMs;
  }

  public boolean isTickReady(long nowMs) {
    return definition.hasPeriodicTicks() && nowMs >= nextTickAtMs && nowMs < expiresAtMs;
  }

  public void advanceTick() {
    if (definition.hasPeriodicTicks()) {
      this.nextTickAtMs += definition.tickIntervalMs();
    }
  }

  public void reapply(@Nullable String newSourceActorId, long appliedAtMs, long durationMs) {
    switch (definition.stackPolicy()) {
      case IGNORE_IF_PRESENT -> { }
      case REFRESH_DURATION -> {
        this.sourceActorId = newSourceActorId;
        this.expiresAtMs = Math.max(this.expiresAtMs, appliedAtMs + Math.max(0L, durationMs));
      }
      case STACK_INTENSITY -> {
        this.sourceActorId = newSourceActorId;
        this.stacks = Math.min(definition.maxStacks(), this.stacks + 1);
        this.expiresAtMs = Math.max(this.expiresAtMs, appliedAtMs + Math.max(0L, durationMs));
      }
    }
  }
}
