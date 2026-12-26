package com.github.srwaggon.mmorpg.item.equipment;

import com.github.srwaggon.mmorpg.item.inventory.Inventory;

import java.util.EnumMap;
import java.util.Map;

public class EquipmentSerializer {

  public Map<EquipmentSlot, Integer> serialize(EquipmentLoadout equipment) {
    Map<EquipmentSlot, Integer> savedSlots = new EnumMap<>(EquipmentSlot.class);
    if (equipment instanceof InPlaceEquipmentLoadout inPlace) {
      savedSlots.putAll(inPlace.bagSlotSnapshot());
    }
    return savedSlots;
  }

  public EquipmentLoadout hydrate(
      Map<EquipmentSlot, Integer> equippedBagSlots,
      Inventory inventory
  ) {
    InPlaceEquipmentLoadout equipment = new InPlaceEquipmentLoadout(inventory);
    if (equippedBagSlots != null) {
      equippedBagSlots.forEach((slot, bagSlotIndex) -> {
        if (bagSlotIndex != null && bagSlotIndex >= 0 && bagSlotIndex < inventory.capacity()) {
          equipment.setEquippedBagSlot(slot, bagSlotIndex);
        }
      });
    }
    return equipment;
  }
}
