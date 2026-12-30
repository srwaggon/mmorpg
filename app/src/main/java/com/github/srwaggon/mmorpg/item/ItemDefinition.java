package com.github.srwaggon.mmorpg.item;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.srwaggon.mmorpg.item.equipment.AmmunitionProfile;
import com.github.srwaggon.mmorpg.item.equipment.ArmorProfile;
import com.github.srwaggon.mmorpg.item.equipment.BlockProfile;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Set;

public record ItemDefinition(
    String id,
    String displayName,
    Set<String> tags,
    ItemType type,
    String spriteId,
    int maximumStackSize,
    EquipmentSlot equipmentSlot,
    @Nullable WeaponProfile weaponProfile,
    @Nullable ArmorProfile armorProfile,
    @Nullable BlockProfile blockProfile,
    @Nullable AmmunitionProfile ammunitionProfile,
    @Nullable PlacePropProfile placePropProfile
) {
  public ItemDefinition {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(displayName, "displayName must not be null");
    Objects.requireNonNull(type, "type must not be null");
    if (maximumStackSize < 1) {
      throw new IllegalArgumentException("maximumStackSize must be at least 1");
    }
    tags = tags == null ? Set.of() : Set.copyOf(tags.stream().map(Tags::normalize).toList());
  }

  @JsonIgnore
  public boolean isStackable() {
    return maximumStackSize > 1;
  }

  @JsonIgnore
  public boolean isEquippable() {
    return equipmentSlot != null;
  }

  public boolean hasTag(String tag) {
    return  tags.contains(Tags.normalize(tag));
  }
}
