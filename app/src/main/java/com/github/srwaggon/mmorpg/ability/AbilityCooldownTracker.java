package com.github.srwaggon.mmorpg.ability;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AbilityCooldownTracker {

  private final Map<String, Long> readyAtMsByAbilityId = new ConcurrentHashMap<>();

  public boolean isReady(String abilityId, long nowMs) {
    return nowMs >= readyAtMsByAbilityId.getOrDefault(abilityId, 0L);
  }

  public long remainingMs(String abilityId, long nowMs) {
    long readyAt = readyAtMsByAbilityId.getOrDefault(abilityId, 0L);
    return Math.max(0L, readyAt - nowMs);
  }

  public void startCooldown(String abilityId, long cooldownMs, long nowMs) {
    if (cooldownMs > 0L) {
      readyAtMsByAbilityId.put(abilityId, nowMs + cooldownMs);
    }
  }

  public void clear() {
    readyAtMsByAbilityId.clear();
  }
}
