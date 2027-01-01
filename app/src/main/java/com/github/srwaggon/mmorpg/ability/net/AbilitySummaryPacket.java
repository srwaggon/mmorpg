package com.github.srwaggon.mmorpg.ability.net;

import com.github.srwaggon.mmorpg.ability.AbilityDefinition;
import org.jspecify.annotations.Nullable;

public record AbilitySummaryPacket(
    String id,
    String displayName,
    @Nullable String description,
    @Nullable String iconSpriteId,
    long cooldownMs,
    String deliveryType,
    String targetFilter,
    boolean passive
) {
  public static AbilitySummaryPacket from(AbilityDefinition definition) {
    return new AbilitySummaryPacket(
        definition.id(),
        definition.displayName(),
        definition.description(),
        definition.iconSpriteId(),
        definition.cooldownMs(),
        definition.delivery().getClass().getSimpleName(),
        definition.targetFilter().name(),
        false
    );
  }
}
