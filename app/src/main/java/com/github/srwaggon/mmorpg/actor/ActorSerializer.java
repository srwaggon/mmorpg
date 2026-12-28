package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.loot.LootTable;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class ActorSerializer {

  private final ItemRegistry itemRegistry;

  public ActorSerializer(ItemRegistry itemRegistry) {
    this.itemRegistry = Objects.requireNonNull(itemRegistry, "itemRegistry must not be null");
  }

  public Actor hydrate(ActorRecord record) {
    Actor actor = new Actor()
        .withId(record.id())
        .withName(record.name())
        .withFactions(record.factions())

        .withRespawnDelayMs(record.respawnDelayMs())

        .withHeight(record.height())
        .withWidth(record.width())

        .withMoveSpeed(record.moveSpeed() > 0f ? record.moveSpeed() : Actor.DEFAULT_MOVE_SPEED)
        .withMovementStyle(record.movementStyle())

        .withAttackCooldownMs(record.attackCooldownMs())
        .withAttackDamageMelee(record.attackDamageMelee())
        .withAttackRangeMelee(record.attackRangeMelee())
        .withConsumesAmmunition(Optional.ofNullable(record.consumesAmmunition()).orElse(true))

        .withHitPointsMaximum(record.hitPointsMaximum())
        .withHitPoints(record.hitPointsMaximum())
        .withBaseDeflections(record.baseDeflections())
        .withBaseResistances(record.baseResistances())
        .withBaseReductions(record.baseReductions())

        .withLootTable(new LootTable(record.lootTable()))

        .withRenderHeight(getEffectiveRenderHeight(record))
        .withRenderWidth(getEffectiveRenderWidth(record))
        .withSpriteId(record.spriteId())
        .withSpriteAnchor(record.spriteAnchor())
        .withColor(record.color());

    hydrateEquipment(actor, record.equipment());
    return actor;
  }

  private void hydrateEquipment(Actor actor, Map<EquipmentSlot, String> equipmentBySlot) {
    equipmentBySlot.forEach((slot, itemId) -> {
      if (itemId == null || itemId.isBlank()) {
        return;
      }
      ItemDefinition definition = itemRegistry.findById(itemId)
          .orElseThrow(() -> new IllegalArgumentException("Unknown equipment itemId '" + itemId + "' on actor '" + actor.id + "'"));
      int quantity = slot == EquipmentSlot.AMMUNITION ? Math.max(1, definition.maximumStackSize()) : 1;
      int remaining = actor.inventory.addItem(definition, quantity);
      if (remaining < quantity) {
        int bagSlotIndex = findLastSlotWithItem(actor, definition.id());
        if (bagSlotIndex >= 0) {
          actor.equipment.equipFromInventory(actor.inventory, bagSlotIndex);
        }
      }
    });
  }

  private int findLastSlotWithItem(Actor actor, String itemId) {
    for (int index = actor.inventory.capacity() - 1; index >= 0; index--) {
      if (actor.inventory.itemAt(index).map(stack -> stack.item().id().equals(itemId)).orElse(false)) {
        return index;
      }
    }
    return -1;
  }

  private float getEffectiveRenderWidth(ActorRecord record) {
    return record.renderWidth() > 0f
        ? record.renderWidth()
        : record.width();
  }

  private float getEffectiveRenderHeight(ActorRecord record) {
    return record.renderHeight() > 0f
        ? record.renderHeight()
        : record.height();
  }
}
