package com.github.srwaggon.mmorpg.item;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.srwaggon.mmorpg.item.equipment.ArmorProfile;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSlot;
import com.github.srwaggon.mmorpg.item.equipment.WeaponProfile;
import com.github.srwaggon.mmorpg.persistence.Identifiable;

import java.util.Objects;

public final class ItemDefinition implements Identifiable<String> {
  private String itemId;
  private String displayName;
  private ItemType type;
  private String spriteId;
  private int maximumStackSize;
  private EquipmentSlot equipmentSlot;
  private WeaponProfile weaponProfile;
  private ArmorProfile armorProfile;

  public ItemDefinition() {}

  public ItemDefinition(String itemId, String displayName, ItemType type, String spriteId, int maximumStackSize, EquipmentSlot equipmentSlot, WeaponProfile weaponProfile, ArmorProfile armorProfile) {
    Objects.requireNonNull(itemId, "itemId must not be null");
    Objects.requireNonNull(displayName, "displayName must not be null");
    Objects.requireNonNull(type, "type must not be null");
    if (maximumStackSize < 1) {
      throw new IllegalArgumentException("maximumStackSize must be at least 1");
    }
    this.itemId = itemId;
    this.displayName = displayName;
    this.type = type;
    this.spriteId = spriteId;
    this.maximumStackSize = maximumStackSize;
    this.equipmentSlot = equipmentSlot;
    this.weaponProfile = weaponProfile;
    this.armorProfile = armorProfile;
  }

  @Override
  public String getId() {
    return itemId;
  }

  @Override
  public void setId(String itemId) {
    this.itemId = itemId;
  }

  @JsonIgnore
  public boolean isStackable() {
    return maximumStackSize > 1;
  }

  @JsonIgnore
  public boolean isEquippable() {
    return equipmentSlot != null;
  }

  public String itemId() {return itemId;}

  public String displayName() {return displayName;}

  public String getDisplayName() {
    return displayName;
  }

  public ItemType type() {return type;}

  public ItemType getType() {
    return type;
  }

  public String spriteId() {return spriteId;}

  public String getSpriteId() {
    return spriteId;
  }

  public int maximumStackSize() {return maximumStackSize;}

  public int getMaximumStackSize() {
    return maximumStackSize;
  }

  public EquipmentSlot equipmentSlot() {return equipmentSlot;}

  public EquipmentSlot getEquipmentSlot() {
    return equipmentSlot;
  }

  public WeaponProfile weaponProfile() {return weaponProfile;}

  public WeaponProfile getWeaponProfile() {
    return weaponProfile;
  }

  public ArmorProfile armorProfile() {return armorProfile;}

  public ArmorProfile getArmorProfile() {
    return armorProfile;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == this) {
      return true;
    }
    if (obj == null || obj.getClass() != this.getClass()) {
      return false;
    }
    var that = (ItemDefinition) obj;
    return Objects.equals(this.itemId, that.itemId) &&
        Objects.equals(this.displayName, that.displayName) &&
        Objects.equals(this.type, that.type) &&
        Objects.equals(this.spriteId, that.spriteId) &&
        this.maximumStackSize == that.maximumStackSize &&
        Objects.equals(this.equipmentSlot, that.equipmentSlot) &&
        Objects.equals(this.weaponProfile, that.weaponProfile) &&
        Objects.equals(this.armorProfile, that.armorProfile);
  }

  @Override
  public int hashCode() {
    return Objects.hash(itemId, displayName, type, spriteId, maximumStackSize, equipmentSlot, weaponProfile, armorProfile);
  }

  @Override
  public String toString() {
    return "ItemDefinition[" +
        "itemId=" + itemId + ", " +
        "displayName=" + displayName + ", " +
        "type=" + type + ", " +
        "spriteId=" + spriteId + ", " +
        "maximumStackSize=" + maximumStackSize + ", " +
        "equipmentSlot=" + equipmentSlot + ", " +
        "weaponProfile=" + weaponProfile + ", " +
        "armorProfile=" + armorProfile + ']';
  }
}
