package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;

import java.util.EnumMap;
import java.util.Map;

public class EquipmentSerializer {

  private final ItemRegistry itemRegistry;

  public EquipmentSerializer(
      ItemRegistry itemRegistry
  ) {
    this.itemRegistry = itemRegistry;
  }

  public Map<EquipmentSlot, String> serialize(EquipmentLoadout equipment) {
    Map<EquipmentSlot, String> savedEquipment = new EnumMap<>(EquipmentSlot.class);
    if (equipment == null) {
      return savedEquipment;
    }

    equipment.snapshot().forEach((slot, stack) ->
        savedEquipment.put(slot, stack.item().getId())
    );
    return savedEquipment;
  }

  public EquipmentLoadout hydrate(Map<EquipmentSlot, String> equippedItemIds) {
    EquipmentLoadout equipment = new EquipmentLoadout();
    if (equippedItemIds != null) {
      equippedItemIds.forEach((slot, itemId) ->
          itemRegistry.findById(itemId).ifPresent(definition ->
              equipment.setEquipped(slot, new ItemStack(definition, 1))
          )
      );
    }
    return equipment;
  }
}
