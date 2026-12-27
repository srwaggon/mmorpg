package com.github.srwaggon.mmorpg.simulation.combat;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.actor.controller.packet.AttackResolver;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.equipment.AmmunitionProfile;
import com.github.srwaggon.mmorpg.item.equipment.AmmunitionType;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.equipment.ProjectileProfile;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.utility.Identities;
import com.github.srwaggon.mmorpg.world.CardinalDirection;
import com.github.srwaggon.mmorpg.world.GameState;

import java.util.Optional;

public class RangedAttackResolver implements AttackResolver {

  private final AttackCooldownResolver attackCooldownResolver;
  private final AttackDamageResolver attackDamageResolver;
  private final AttackDamageTypeResolver attackDamageTypeResolver;
  private final AttackRangeResolver attackRangeResolver;

  public RangedAttackResolver(
      AttackCooldownResolver attackCooldownResolver,
      AttackDamageResolver attackDamageResolver,
      AttackDamageTypeResolver attackDamageTypeResolver,
      AttackRangeResolver attackRangeResolver
  ) {
    this.attackCooldownResolver = attackCooldownResolver;
    this.attackDamageResolver = attackDamageResolver;
    this.attackDamageTypeResolver = attackDamageTypeResolver;
    this.attackRangeResolver = attackRangeResolver;
  }

  @Override
  public void resolve(GameState gameState, Actor attacker, CardinalDirection direction, long nowMs) {
    if (!attacker.isAlive()) {
      return;
    }
    Optional<WeaponProfile> weaponOptional = attacker.getEquipment().equippedWeapon()
        .filter(WeaponProfile::isRanged);
    if (weaponOptional.isEmpty()) {
      return;
    }

    float cooldownMs = attackCooldownResolver.effectiveAttackCooldownMs(attacker);
    if (nowMs - attacker.lastAttackTimeMs < cooldownMs) {
      return;
    }

    ProjectileProfile projectileProfile = weaponOptional.get().projectileProfile();
    Optional<AmmunitionProfile> ammoProfile = resolveAndConsumeAmmunition(attacker, projectileProfile.requiredAmmunitionType());
    if (requiresAmmunition(projectileProfile) && ammoProfile.isEmpty()) {
      return;
    }

    attacker.lastAttackTimeMs = nowMs;

    int snapshotDamage = attackDamageResolver.effectiveAttackDamage(attacker)
        + ammoProfile.map(AmmunitionProfile::bonusDamage).orElse(0);
    DamageType snapshotDamageType = ammoProfile
        .map(AmmunitionProfile::damageTypeOverride)
        .orElseGet(() -> attackDamageTypeResolver.effectiveDamageType(attacker));
    String spriteId = ammoProfile
        .map(AmmunitionProfile::spriteIdOverride)
        .orElse(projectileProfile.spriteId());
    float speed = projectileProfile.speed()
        * ammoProfile.map(AmmunitionProfile::speedMultiplier).orElse(1.0f);

    float rangePixels = attackRangeResolver.effectiveAttackRange(attacker);
    long lifetimeMs = Math.max(100L, Math.round((rangePixels / speed) * 1000f));

    float width = direction.isHorizontal() ? projectileProfile.height() : projectileProfile.width();
    float height = direction.isHorizontal() ? projectileProfile.width() : projectileProfile.height();

    Projectile projectile = new Projectile(
        Identities.newUnique("projectile-", ""),
        attacker.id,
        attacker.factions,
        attacker.mapId,
        spriteId,
        direction,
        projectileProfile.renderWidth(),
        projectileProfile.renderHeight(),
        attacker.centerX() - (width / 2f),
        attacker.centerY() - (height / 2f),
        width,
        height,
        direction.stepX * speed,
        direction.stepY * speed,
        snapshotDamage,
        snapshotDamageType,
        nowMs + lifetimeMs
    );
    gameState.addProjectile(projectile);
  }

  private boolean requiresAmmunition(ProjectileProfile projectileProfile) {
    return projectileProfile.requiredAmmunitionType() != null;
  }

  private Optional<AmmunitionProfile> resolveAndConsumeAmmunition(Actor attacker, AmmunitionType requiredAmmunitionType) {
    if (requiredAmmunitionType == null) {
      return Optional.empty();
    }
    Optional<ItemStack> ammoSlot = attacker.getEquipment().itemInSlot(EquipmentSlot.AMMUNITION);
    if (!matchesAmmunitionType(ammoSlot, requiredAmmunitionType)) {
      if (!attacker.getEquipment().equipMatchingAmmunition(requiredAmmunitionType)) {
      return Optional.empty();
    }
      ammoSlot = attacker.getEquipment().itemInSlot(EquipmentSlot.AMMUNITION);
    }

    if (!matchesAmmunitionType(ammoSlot, requiredAmmunitionType)) {
      return Optional.empty();
    }

    ItemDefinition ammoDefinition = ammoSlot.get().item();
    if (attacker.consumesAmmunition()) {
      if (!attacker.getEquipment().consumeEquipped(EquipmentSlot.AMMUNITION, attacker.inventory, 1)) {
        return Optional.empty();
      }

      if (attacker.getEquipment().itemInSlot(EquipmentSlot.AMMUNITION).isEmpty()) {
        attacker.getEquipment().equipMatchingAmmunition(requiredAmmunitionType);
      }

      attacker.inventoryDirty = true;
    }

    AmmunitionProfile profile = ammoDefinition.ammunitionProfile() != null
        ? ammoDefinition.ammunitionProfile()
        : new AmmunitionProfile(requiredAmmunitionType, 0, null, null, 1.0f);
    return Optional.of(profile);
  }

  private boolean matchesAmmunitionType(
      Optional<ItemStack> ammoSlot,
      AmmunitionType requiredAmmunitionType
  ) {
    return ammoSlot
        .map(ItemStack::item)
        .map(ItemDefinition::ammunitionProfile)
        .map(AmmunitionProfile::ammunitionType)
        .filter(type -> type == requiredAmmunitionType)
        .isPresent();
  }

}
