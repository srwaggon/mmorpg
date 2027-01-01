package com.github.srwaggon.mmorpg.effect;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.prop.Prop;
import com.github.srwaggon.mmorpg.prop.PropPlacementService;
import com.github.srwaggon.mmorpg.prop.destruct.DestructibleProfile;
import com.github.srwaggon.mmorpg.simulation.combat.CombatHit;
import com.github.srwaggon.mmorpg.simulation.combat.DamageDealtEvent;
import com.github.srwaggon.mmorpg.simulation.movement.collision.Knockback;
import com.github.srwaggon.mmorpg.simulation.movement.collision.SizedMovable;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.entity.EffectReceiver;
import com.github.srwaggon.mmorpg.world.entity.Positioned;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class EffectApplier {

  private final CombatHit combatHit;
  private final PropPlacementService propPlacementService;
  private final StatusEffectRegistry statusEffectRegistry;

  public EffectApplier(
      CombatHit combatHit,
      PropPlacementService propPlacementService,
      StatusEffectRegistry statusEffectRegistry
  ) {
    this.combatHit = Objects.requireNonNull(combatHit);
    this.propPlacementService = Objects.requireNonNull(propPlacementService);
    this.statusEffectRegistry = Objects.requireNonNull(statusEffectRegistry);
  }

  public void applyAll(
      GameState gameState,
      @Nullable Actor source,
      @Nullable Positioned origin,
      @Nullable CardinalDirection direction,
      EffectReceiver target,
      List<Effect> effects,
      long nowMs
  ) {
    if (effects == null || effects.isEmpty()) {
      return;
    }
    for (Effect effect : effects) {
      apply(gameState, source, origin, direction, target, effect, nowMs);
    }
  }

  public void apply(
      GameState gameState,
      @Nullable Actor source,
      @Nullable Positioned origin,
      @Nullable CardinalDirection direction,
      EffectReceiver target,
      Effect effect,
      long nowMs
  ) {
    if (target == null || !target.canReceiveEffects()) {
      return;
    }

    switch (effect) {
      case Effect.InstantDamage damage ->
          applyDamage(gameState, source, direction, target, damage, nowMs);
      case Effect.InstantHeal heal ->
          applyHeal(target, heal);
      case Effect.KnockbackImpulse knockback ->
          applyKnockback(gameState, origin, direction, target, knockback);
      case Effect.SpawnProp ignored -> {}
//          applySpawnProp(gameState, source, target, spawnProp, nowMs);
      case Effect.ApplyStatus applyStatus -> {
          applyStatus(source, target, applyStatus, nowMs);
      }
    }
  }

  private void applyDamage(
      GameState gameState,
      @Nullable Actor source,
      @Nullable CardinalDirection direction,
      EffectReceiver target,
      Effect.InstantDamage damage,
      long nowMs
  ) {
    if (damage.amount() <= 0) {
      return;
    }

    if (target instanceof Actor targetActor) {
      combatHit.apply(
          gameState,
          source,
          targetActor,
          direction,
          damage.amount(),
          damage.damageType(),
          damage.bypassMitigation(),
          false,
          nowMs
      );
    } else if (target instanceof Prop targetProp) {
      DestructibleProfile destructible = targetProp.definition().destructibleProfile();
      if (destructible != null) {
        targetProp.applyDamage(damage.amount(), destructible.depletionProfile(), nowMs);
        gameState.emit(new DamageDealtEvent(
            targetProp.mapId(),
            targetProp.id(),
            damage.amount(),
            targetProp.x(),
            targetProp.y()
        ));
      }
    }
  }

  private void applyHeal(EffectReceiver target, Effect.InstantHeal heal) {
    if (heal.amount() <= 0) {
      return;
    }

    if (target instanceof Actor targetActor && targetActor.isAlive()) {
      targetActor.hitPoints = Math.min(
          targetActor.hitPointsMaximum,
          targetActor.hitPoints + heal.amount()
      );
    }
  }

  private void applyKnockback(
      GameState gameState,
      @Nullable Positioned origin,
      @Nullable CardinalDirection direction,
      EffectReceiver target,
      Effect.KnockbackImpulse knockback
  ) {
    if (!(target instanceof SizedMovable movable) || knockback.distancePixels() <= 0f) {
      return;
    }

    if (direction != null) {
      Knockback.apply(movable, direction, knockback.distancePixels(), gameState);
      return;
    }

    if (origin != null && origin.isOnMap(movable.mapId())) {
      float offsetX = movable.centerX() - origin.x();
      float offsetY = movable.centerY() - origin.y();
      float length = (float) Math.hypot(offsetX, offsetY);
      if (length > 0.0001f) {
        float pushX = (offsetX / length) * knockback.distancePixels();
        float pushY = (offsetY / length) * knockback.distancePixels();
        Knockback.applyVector(movable, pushX, pushY, gameState);
      }
    }
  }

  private void applySpawnProp(
      GameState gameState,
      @Nullable Actor source,
      Positioned location,
      Effect.SpawnProp spawnProp,
      long nowMs
  ) {
    String ownerActorId = source != null ? source.id : null;
    PropPlacementService.PlacementRequest request = new PropPlacementService.PlacementRequest(
        spawnProp.propDefinitionId(),
        ownerActorId,
        true,
        spawnProp.ttlMs(),
        spawnProp.maxActivePerOwner(),
        spawnProp.snapToTileCenter(),
        spawnProp.requireWalkableTile(),
        spawnProp.blockIfSolidOverlap()
    );
    propPlacementService.tryPlaceAt(
        gameState,
        location.mapId(),
        location.x(),
        location.y(),
        request,
        nowMs
    );
  }

  private void applyStatus(
      @Nullable Actor source,
      EffectReceiver target,
      Effect.ApplyStatus applyStatus,
      long nowMs
  ) {
    if (applyStatus.durationMs() <= 0L) {
      return;
    }

    StatusEffectDefinition resolved = applyStatus.status();
    if (resolved == null && applyStatus.statusEffectId() != null) {
      resolved = statusEffectRegistry.findById(applyStatus.statusEffectId()).orElse(null);
    }
    if (resolved == null) {
      return;
    }

    String sourceActorId = source != null ? source.id : null;
    target.activeEffects().apply(
        resolved,
        sourceActorId,
        nowMs,
        applyStatus.durationMs()
    );
  }

  public void applyAtLocation(
      GameState gameState,
      @Nullable Actor source,
      Positioned location,
      List<Effect> effects,
      long nowMs
  ) {
    if (location == null || effects == null || effects.isEmpty()) {
      return;
    }
    for (Effect effect : effects) {
      if (effect instanceof Effect.SpawnProp spawnProp) {
        applySpawnProp(gameState, source, location, spawnProp, nowMs);
      }
    }
  }


}
