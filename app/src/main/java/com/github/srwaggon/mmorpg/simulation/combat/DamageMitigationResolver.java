package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.equipment.BlockProfile;
import com.github.srwaggon.mmorpg.world.CardinalDirection;

import java.util.Optional;

public class DamageMitigationResolver {

  private static final float RESISTANCE_SCALE = 100f;
  private static final int MINIMUM_DAMAGE_FLOOR = 1;

  public record MitigationOutcome(
      int finalDamage,
      boolean blocked,
      boolean parried
  ) {}

  public MitigationOutcome mitigate(
      Actor target,
      CardinalDirection incomingDirection,
      int rawDamage,
      DamageType damageType,
      long nowMs
  ) {
    if (rawDamage <= 0) {
      return new MitigationOutcome(0, false, false);
    }

    Optional<BlockProfile> activeBlock = activeFrontalBlock(target, incomingDirection);
    boolean isBlocked = activeBlock.isPresent();
    boolean isParry = isBlocked && target.isParrying(nowMs);

    int afterDeflection = Math.max(0, rawDamage - totalDeflection(target, damageType, activeBlock, isParry));

    int totalRating = totalResistanceRating(target, damageType, activeBlock);
    float afterResistance = afterDeflection * calculateMultiplier(totalRating);

    int finalDamage = Math.round(afterResistance) - totalReduction(target, damageType, activeBlock);
    return new MitigationOutcome(Math.max(MINIMUM_DAMAGE_FLOOR, finalDamage), isBlocked, isParry);
  }

  public Optional<BlockProfile> activeFrontalBlock(Actor target, CardinalDirection incomingDirection) {
    if (!target.isBlocking() || incomingDirection == null || incomingDirection != target.facing.opposite()) {
      return Optional.empty();
    }
    return target.getEquipment().equippedBlockProfile();
  }

  private int totalDeflection(
      Actor target,
      DamageType damageType,
      Optional<BlockProfile> activeBlock,
      boolean isParry
  ) {
    // Future hooks: active blocking/parry stance, heavy armor deflection bonuses, active buffs
    int passive =
        target.baseDeflectionFor(damageType)
            + target.getEquipment().totalDeflection(damageType)
            + target.activeEffects().bonusDeflection(damageType);
    int active = activeBlock.map(block -> activeDeflection(block, damageType, isParry)).orElse(0);
    return passive + active;
  }

  private int activeDeflection(BlockProfile block, DamageType damageType, boolean isParry) {
    int base = block.deflectionFor(damageType);
    return isParry ? Math.round(base * block.parryDeflectionMultiplier()) : base;
  }

  private int totalResistanceRating(
      Actor target,
      DamageType damageType,
      Optional<BlockProfile> activeBlock
  ) {
    // Future hooks: skill levels (light/heavy armor, poise), raw attributes, active buffs/debuffs
    int passive =
        target.baseResistanceFor(damageType)
            + target.getEquipment().totalResistance(damageType)
            + target.activeEffects().bonusResistance(damageType);
    int active = activeBlock.map(block -> block.resistanceFor(damageType)).orElse(0);
    return passive + active;
  }

  private int totalReduction(
      Actor target,
      DamageType damageType,
      Optional<BlockProfile> activeBlock
  ) {
    // Future hooks: rare mastery milestones, stoneskin/ward consumables, active buffs
    int passive =
        target.baseReductionFor(damageType)
            + target.getEquipment().totalReduction(damageType)
            + target.activeEffects().bonusReduction(damageType);
    int active = activeBlock.map(block -> block.reductionFor(damageType)).orElse(0);
    return passive + active;
  }

  private float calculateMultiplier(int totalRating) {
    if (totalRating >= 0) {
      return RESISTANCE_SCALE / (RESISTANCE_SCALE + totalRating);
    }
    return 1f + (Math.abs(totalRating) / RESISTANCE_SCALE);
  }
}
