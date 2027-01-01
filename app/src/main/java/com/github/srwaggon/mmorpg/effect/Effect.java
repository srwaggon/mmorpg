package com.github.srwaggon.mmorpg.effect;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;

import org.jspecify.annotations.Nullable;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Effect.ApplyStatus.class, name = "APPLY_STATUS"),
    @JsonSubTypes.Type(value = Effect.InstantDamage.class, name = "INSTANT_DAMAGE"),
    @JsonSubTypes.Type(value = Effect.InstantHeal.class, name = "INSTANT_HEAL"),
    @JsonSubTypes.Type(value = Effect.KnockbackImpulse.class, name = "KNOCKBACK"),
    @JsonSubTypes.Type(value = Effect.SpawnProp.class, name = "SPAWN_PROP")
})
public sealed interface Effect permits
    Effect.ApplyStatus,
    Effect.InstantDamage,
    Effect.InstantHeal,
    Effect.KnockbackImpulse,
    Effect.SpawnProp {

  record ApplyStatus(
      @Nullable String statusEffectId,
      @Nullable StatusEffectDefinition status,
      long durationMs
  ) implements Effect {
    public ApplyStatus(StatusEffectDefinition status, long durationMs) {
      this(status != null ? status.id() : null, status, durationMs);
    }

    public ApplyStatus(String statusEffectId, long durationMs) {
      this(statusEffectId, null, durationMs);
    }
  }


  record InstantDamage(
      int amount,
      DamageType damageType,
      boolean bypassMitigation
  ) implements Effect {
    public InstantDamage {
      damageType = damageType != null ? damageType : DamageType.PHYSICAL;
    }
  }

  record InstantHeal(int amount) implements Effect {}

  record KnockbackImpulse(float distancePixels) implements Effect {}

  record SpawnProp(
      String propDefinitionId,
      @Nullable Long ttlMs,
      int maxActivePerOwner,
      boolean snapToTileCenter,
      boolean requireWalkableTile,
      boolean blockIfSolidOverlap
  ) implements Effect {
    public SpawnProp(String propDefinitionId, @Nullable Long ttlMs) {
      this(propDefinitionId, ttlMs, 0, false, false, false);
    }
  }

}
