package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.world.SpriteAnchor;
import com.github.srwaggon.mmorpg.faction.FactionMembership;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.loot.LootDropEntry;
import com.github.srwaggon.mmorpg.simulation.combat.DamageType;
import com.github.srwaggon.mmorpg.simulation.movement.MovementStyle;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public record ActorRecord(
    String id,
    String name,
    FactionMembership factions,
    long respawnDelayMs,
    float width,
    float height,
    int hitPointsMaximum,
    Map<DamageType, Integer> baseDeflections,
    Map<DamageType, Integer> baseResistances,
    Map<DamageType, Integer> baseReductions,
    float moveSpeed,
    MovementStyle movementStyle,
    long attackCooldownMs,
    int attackDamageMelee,
    float attackRangeMelee,
    @Nullable Boolean consumesAmmunition,
    Map<EquipmentSlot, String> equipment,
    List<LootDropEntry> lootTable,
    String spriteId,
    float renderWidth,
    float renderHeight,
    SpriteAnchor spriteAnchor,
    String color
) {
  public ActorRecord {
    baseDeflections = baseDeflections == null ? Map.of() : Map.copyOf(baseDeflections);
    baseResistances = baseResistances == null ? Map.of() : Map.copyOf(baseResistances);
    baseReductions = baseReductions == null ? Map.of() : Map.copyOf(baseReductions);
    moveSpeed = moveSpeed > 0f ? moveSpeed : Actor.DEFAULT_MOVE_SPEED;
    movementStyle = movementStyle != null ? movementStyle : MovementStyle.WalkingMovement.INSTANCE;
    consumesAmmunition = consumesAmmunition != null ? consumesAmmunition : Boolean.FALSE;
    equipment = equipment == null ? Map.of() : Map.copyOf(equipment);
    lootTable = lootTable == null ? List.of() : List.copyOf(lootTable);
  }
}
