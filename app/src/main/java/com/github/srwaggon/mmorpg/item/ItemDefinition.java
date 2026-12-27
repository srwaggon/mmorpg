package com.github.srwaggon.mmorpg.item;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.srwaggon.mmorpg.item.equipment.ArmorProfile;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;

import java.util.Objects;

public record ItemDefinition(
    String id,
    String displayName,
    ItemType type,
    String spriteId,
    int maximumStackSize,
    EquipmentSlot equipmentSlot,
    WeaponProfile weaponProfile,
    ArmorProfile armorProfile
) {
  public ItemDefinition {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(displayName, "displayName must not be null");
    Objects.requireNonNull(type, "type must not be null");
    if (maximumStackSize < 1) {
      throw new IllegalArgumentException("maximumStackSize must be at least 1");
    }
  }

  @JsonIgnore
  public boolean isStackable() {
    return maximumStackSize > 1;
  }

  @JsonIgnore
  public boolean isEquippable() {
    return equipmentSlot != null;
  }
}
