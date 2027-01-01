package com.github.srwaggon.mmorpg.ability;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.github.srwaggon.mmorpg.effect.Effect;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public record AbilityDefinition(
    String id,
    String displayName,
    @Nullable String description,
    @Nullable String iconSpriteId,
    long cooldownMs,
    DeliveryMode delivery,
    TargetFilter targetFilter,
    List<Effect> effects
) {

  public enum TargetFilter {
    SELF,
    ALLIES,
    HOSTILES,
    ANY_EFFECT_RECEIVER
  }

  @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
  @JsonSubTypes({
      @JsonSubTypes.Type(value = DeliveryMode.Self.class, name = "SELF"),
      @JsonSubTypes.Type(value = DeliveryMode.DirectionalArc.class, name = "DIRECTIONAL_ARC"),
      @JsonSubTypes.Type(value = DeliveryMode.AreaAroundCaster.class, name = "AREA_AROUND_CASTER"),
      @JsonSubTypes.Type(value = DeliveryMode.TargetedPoint.class, name = "TARGETED_POINT"),
      @JsonSubTypes.Type(value = DeliveryMode.SpawnProjectile.class, name = "SPAWN_PROJECTILE")
  })
  public sealed interface DeliveryMode permits
      DeliveryMode.Self,
      DeliveryMode.DirectionalArc,
      DeliveryMode.AreaAroundCaster,
      DeliveryMode.TargetedPoint,
      DeliveryMode.SpawnProjectile {

    record Self() implements DeliveryMode {}

    record DirectionalArc(
        float rangePixels,
        float halfArcDegrees
    ) implements DeliveryMode {}

    record AreaAroundCaster(
        float radiusPixels,
        boolean includeCaster
    ) implements DeliveryMode {}

    record TargetedPoint(
        float maxRangePixels,
        float radiusPixels,
        boolean includeCaster
    ) implements DeliveryMode {}

    record SpawnProjectile(
        String spriteId,
        float speed,
        float rangePixels,
        float width,
        float height,
        float renderWidth,
        float renderHeight,
        boolean triggerEffectsOnWallHit,
        boolean triggerEffectsOnExpire
    ) implements DeliveryMode {}
  }

  public AbilityDefinition {
    Objects.requireNonNull(id, "id must not be null");
    displayName = displayName != null ? displayName : id;
    cooldownMs = Math.max(0L, cooldownMs);
    delivery = delivery != null ? delivery : new DeliveryMode.Self();
    targetFilter = targetFilter != null ? targetFilter : TargetFilter.HOSTILES;
    effects = effects == null ? List.of() : List.copyOf(effects);
  }
}
