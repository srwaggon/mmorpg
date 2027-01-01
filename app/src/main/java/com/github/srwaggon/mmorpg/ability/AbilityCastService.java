package com.github.srwaggon.mmorpg.ability;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.effect.EffectApplier;
import com.github.srwaggon.mmorpg.prop.Prop;
import com.github.srwaggon.mmorpg.simulation.combat.ConeGeometry;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;
import com.github.srwaggon.mmorpg.simulation.combat.Projectile;
import com.github.srwaggon.mmorpg.simulation.combat.TargetingPolicy;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SimpleSizedMovable;
import com.github.srwaggon.mmorpg.utility.Distance;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.entity.EffectReceiver;
import com.github.srwaggon.mmorpg.world.entity.Positioned;
import com.github.srwaggon.mmorpg.world.entity.Sized;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class AbilityCastService {

  private final AbilityRegistry abilityRegistry;
  private final EffectApplier effectApplier;
  private final TargetingPolicy targetingPolicy;

  public AbilityCastService(
      AbilityRegistry abilityRegistry,
      EffectApplier effectApplier,
      TargetingPolicy targetingPolicy
  ) {
    this.abilityRegistry = Objects.requireNonNull(abilityRegistry);
    this.effectApplier = Objects.requireNonNull(effectApplier);
    this.targetingPolicy = Objects.requireNonNull(targetingPolicy);
  }

  public boolean tryCast(
      GameState gameState,
      Actor caster,
      String abilityId,
      @Nullable CardinalDirection direction,
      @Nullable Float targetX,
      @Nullable Float targetY,
      long nowMs
  ) {
    if (caster == null || !caster.isAlive() || caster.mapId == null) {
      return false;
    }

    Optional<AbilityDefinition> definitionOpt = abilityRegistry.findById(abilityId);
    if (definitionOpt.isEmpty()) {
      return false;
    }

    AbilityDefinition ability = definitionOpt.get();
    if (!caster.abilityCooldowns().isReady(ability.id(), nowMs)) {
      return false;
    }

    Actor selectedTarget = caster.targetActorId != null
        ? gameState.findActor(caster.targetActorId).filter(Actor::isAlive).orElse(null)
        : null;

    CardinalDirection resolvedDirection = direction != null
        ? direction
        : (selectedTarget != null ? caster.directionToward(selectedTarget) : caster.facing);


    caster.facing = resolvedDirection;
    caster.abilityCooldowns().startCooldown(ability.id(), ability.cooldownMs(), nowMs);

    switch (ability.delivery()) {
      case AbilityDefinition.DeliveryMode.Self ignored ->
          applyAbilityEffects(gameState, caster, caster, resolvedDirection, List.of(caster), ability, nowMs);

      case AbilityDefinition.DeliveryMode.DirectionalArc arc -> {
        List<EffectReceiver> targets = findArcTargets(gameState, caster, resolvedDirection, arc, ability.targetFilter());
        applyAbilityEffects(gameState, caster, caster, resolvedDirection, targets, ability, nowMs);
      }

      case AbilityDefinition.DeliveryMode.AreaAroundCaster area -> {
        Positioned center = new SimpleSizedMovable(caster.mapId, caster.centerX(), caster.centerY(), 0f, 0f);
        List<EffectReceiver> targets = findRadiusTargets(gameState, caster, center, area.radiusPixels(), area.includeCaster(), ability.targetFilter());
        applyAbilityEffects(gameState, caster, center, null, targets, ability, nowMs);
      }

      case AbilityDefinition.DeliveryMode.TargetedPoint point -> {
        Float effectiveX = targetX != null ? targetX : (selectedTarget != null ? selectedTarget.centerX() : null);
        Float effectiveY = targetY != null ? targetY : (selectedTarget != null ? selectedTarget.centerY() : null);
        Positioned impactPoint = resolveClampedPoint(caster, effectiveX, effectiveY, point.maxRangePixels());
        List<EffectReceiver> targets = findRadiusTargets(gameState, caster, impactPoint, point.radiusPixels(), point.includeCaster(), ability.targetFilter());
        applyAbilityEffects(gameState, caster, impactPoint, null, targets, ability, nowMs);
      }

      case AbilityDefinition.DeliveryMode.SpawnProjectile projectileSpec ->
          spawnAbilityProjectile(gameState, caster, resolvedDirection, projectileSpec, ability, nowMs);
    }

    return true;
  }

  private void applyAbilityEffects(
      GameState gameState,
      Actor caster,
      Positioned origin,
      @Nullable CardinalDirection direction,
      List<EffectReceiver> targets,
      AbilityDefinition ability,
      long nowMs
  ) {
    effectApplier.applyAtLocation(gameState, caster, origin, ability.effects(), nowMs);
    for (EffectReceiver target : targets) {
      effectApplier.applyAll(gameState, caster, origin, direction, target, ability.effects(), nowMs);
    }
  }

  private Positioned resolveClampedPoint(Actor caster, @Nullable Float rawX, @Nullable Float rawY, float maxRangePixels) {
    float desiredX = rawX != null ? rawX : caster.centerX();
    float desiredY = rawY != null ? rawY : caster.centerY();
    float dx = desiredX - caster.centerX();
    float dy = desiredY - caster.centerY();
    float distance = (float) Math.hypot(dx, dy);
    if (maxRangePixels > 0f && distance > maxRangePixels) {
      float scale = maxRangePixels / distance;
      desiredX = caster.centerX() + dx * scale;
      desiredY = caster.centerY() + dy * scale;
    }
    return new SimpleSizedMovable(caster.mapId, desiredX, desiredY, 0f, 0f);
  }

  private List<EffectReceiver> findArcTargets(
      GameState gameState,
      Actor caster,
      CardinalDirection direction,
      AbilityDefinition.DeliveryMode.DirectionalArc arc,
      AbilityDefinition.TargetFilter filter
  ) {
    float halfArcRadians = (float) Math.toRadians(arc.halfArcDegrees());
    List<EffectReceiver> matches = new ArrayList<>();

    for (Actor candidate : gameState.actorsOnMap(caster.mapId)) {
      if (!matchesTargetFilter(caster, candidate, false, filter)) {
        continue;
      }
      if (ConeGeometry.intersectsBox(
          caster.centerX(),
          caster.centerY(),
          direction.angleRadians,
          candidate.x(),
          candidate.y(),
          candidate.width(),
          candidate.height(),
          arc.rangePixels(),
          halfArcRadians
      )) {
        matches.add(candidate);
      }
    }

    gameState.getMap(caster.mapId).ifPresent(tileMap -> {
      for (Prop prop : tileMap.props()) {
        if (!prop.canReceiveEffects() || filter == AbilityDefinition.TargetFilter.SELF || filter == AbilityDefinition.TargetFilter.ALLIES) {
          continue;
        }
        Sized bounds = prop.walkingCollisionBounds()
            .orElseGet(() -> new SimpleSizedMovable(prop.mapId(), prop.x() - 8f, prop.y() - 8f, 16f, 16f));
        if (ConeGeometry.intersectsBox(
            caster.centerX(),
            caster.centerY(),
            direction.angleRadians,
            bounds.x(),
            bounds.y(),
            bounds.width(),
            bounds.height(),
            arc.rangePixels(),
            halfArcRadians
        )) {
          matches.add(prop);
        }
      }
    });

    return matches;
  }

  private List<EffectReceiver> findRadiusTargets(
      GameState gameState,
      Actor caster,
      Positioned center,
      float radiusPixels,
      boolean includeCaster,
      AbilityDefinition.TargetFilter filter
  ) {
    List<EffectReceiver> matches = new ArrayList<>();

    for (Actor candidate : gameState.actorsOnMap(caster.mapId)) {
      if (!matchesTargetFilter(caster, candidate, includeCaster, filter)) {
        continue;
      }
      float distance = Distance.between(center.x(), center.y(), candidate.centerX(), candidate.centerY());
      if (distance <= radiusPixels) {
        matches.add(candidate);
      }
    }

    gameState.getMap(caster.mapId).ifPresent(tileMap -> {
      for (Prop prop : tileMap.props()) {
        if (!prop.canReceiveEffects() || filter == AbilityDefinition.TargetFilter.SELF || filter == AbilityDefinition.TargetFilter.ALLIES) {
          continue;
        }
        float distance = Distance.between(center.x(), center.y(), prop.x(), prop.y());
        if (distance <= radiusPixels) {
          matches.add(prop);
        }
      }
    });

    return matches;
  }

  private boolean matchesTargetFilter(
      Actor caster,
      Actor candidate,
      boolean includeCaster,
      AbilityDefinition.TargetFilter filter
  ) {
    if (!candidate.isAlive()) {
      return false;
    }
    if (candidate == caster) {
      return includeCaster || filter == AbilityDefinition.TargetFilter.SELF;
    }
    return switch (filter) {
      case SELF -> false;
      case ANY_EFFECT_RECEIVER -> true;
      case HOSTILES -> targetingPolicy.isAllowedToHurt(caster, candidate);
      case ALLIES -> !targetingPolicy.isAllowedToHurt(caster, candidate);
    };
  }

  private void spawnAbilityProjectile(
      GameState gameState,
      Actor caster,
      CardinalDirection direction,
      AbilityDefinition.DeliveryMode.SpawnProjectile spec,
      AbilityDefinition ability,
      long nowMs
  ) {
    float speed = Math.max(1f, spec.speed());
    long lifetimeMs = Math.max(100L, Math.round((spec.rangePixels() / speed) * 1000f));
    float width = direction.isHorizontal() ? spec.height() : spec.width();
    float height = direction.isHorizontal() ? spec.width() : spec.height();

    Projectile projectile = new Projectile(
        Identities.newUnique("projectile-", ""),
        caster.id,
        caster.factions,
        caster.mapId,
        spec.spriteId(),
        direction,
        spec.renderWidth(),
        spec.renderHeight(),
        caster.centerX() - (width / 2f),
        caster.centerY() - (height / 2f),
        width,
        height,
        direction.stepX * speed,
        direction.stepY * speed,
        0,
        DamageType.ARCANE,
        nowMs + lifetimeMs,
        ability.effects(),
        spec.triggerEffectsOnWallHit(),
        spec.triggerEffectsOnExpire()
    );

    gameState.addProjectile(projectile);
  }
}
