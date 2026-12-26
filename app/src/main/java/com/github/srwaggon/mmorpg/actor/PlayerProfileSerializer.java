package com.github.srwaggon.mmorpg.actor;

import com.github.srwaggon.mmorpg.item.equipment.EquipmentLoadout;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSerializer;
import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.inventory.InventorySerializer;

import static com.github.srwaggon.mmorpg.actor.Actor.DEFAULT_INVENTORY_CAPACITY;

public class PlayerProfileSerializer {

  private final EquipmentSerializer equipmentSerializer;
  private final InventorySerializer inventorySerializer;

  public PlayerProfileSerializer(
      EquipmentSerializer equipmentSerializer,
      InventorySerializer inventorySerializer
  ) {
    this.equipmentSerializer = equipmentSerializer;
    this.inventorySerializer = inventorySerializer;
  }

  public PlayerProfile serialize(Actor actor) {
    PlayerProfile profile = new PlayerProfile();
    profile.setId(actor.id);
    profile.setName(actor.name);
    profile.setColor(actor.color);
    profile.setMapId(actor.mapId);
    profile.setX(actor.x);
    profile.setY(actor.y);
    profile.setWidth(actor.width);
    profile.setHeight(actor.height);
    profile.setSpriteId(actor.spriteId);
    profile.setRenderWidth(actor.renderWidth);
    profile.setRenderHeight(actor.renderHeight);
    profile.setSpriteAnchor(actor.spriteAnchor);
    profile.setSpawnMapId(actor.spawnMapId);
    profile.setSpawnX(actor.spawnX);
    profile.setSpawnY(actor.spawnY);
    profile.setHitPoints(actor.hitPoints);
    profile.setHitPointsMaximum(actor.hitPointsMaximum);
    profile.setFactions(actor.factions);
    profile.setMoveSpeed(actor.moveSpeed);
    profile.setMovementStyle(actor.movementStyle);
    profile.setInventorySlots(inventorySerializer.serialize(actor.inventory));
//    profile.setEquippedItemIds(equipmentSerializer.serialize(actor.equipment));
    profile.setEquippedBagSlots(equipmentSerializer.serialize(actor.equipment));
    profile.setMapId(actor.isAlive() ? actor.mapId : actor.spawnMapId);
    profile.setX(actor.isAlive() ? actor.x : actor.spawnX);
    profile.setY(actor.isAlive() ? actor.y : actor.spawnY);
    profile.setHitPoints(actor.isAlive() ? actor.hitPoints : actor.hitPointsMaximum);
    return profile;
  }

  public Actor hydrate(
      PlayerProfile profile
  ) {
    Inventory inventory = inventorySerializer.hydrate(profile.getInventorySlots(), DEFAULT_INVENTORY_CAPACITY);
    EquipmentLoadout equipmentLoadout = equipmentSerializer.hydrate(profile.getEquippedBagSlots(), inventory);
    return new Actor()
        .withId(profile.getId())
        .withColor(profile.getColor())
        .withController(null)
        .withFactions(profile.getFactions())
        .withHitPointsMaximum(profile.getHitPointsMaximum())
        .withHitPoints(profile.getHitPoints())
        .withMoveSpeed(profile.getMoveSpeed())
        .withMovementStyle(profile.getMovementStyle())
        .withName(profile.getName())
        .withRespawnDelayMs(profile.getRespawnDelayMs())
        .withRenderWidth(profile.getRenderWidth())
        .withRenderHeight(profile.getRenderHeight())
        .withSpawnMapId(profile.getSpawnMapId())
        .withSpawnX(profile.getSpawnX())
        .withSpawnY(profile.getSpawnY())
        .withSpriteId(profile.getSpriteId())
        .withWidth(profile.getWidth())
        .withHeight(profile.getHeight())
        .withMapId(profile.getMapId())
        .withX(profile.getX())
        .withY(profile.getY())
        .withInventory(inventory)
        .withEquipment(equipmentLoadout)
        ;
  }

}
