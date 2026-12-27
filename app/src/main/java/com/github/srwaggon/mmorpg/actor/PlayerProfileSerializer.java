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

  public PlayerProfileRecord serialize(Actor actor) {
    PlayerProfileRecord profile = new PlayerProfileRecord();
    profile.setId(actor.id);
    profile.setName(actor.name);
    profile.setFactions(actor.factions);

    profile.setSpawnMapId(actor.spawnMapId);
    profile.setSpawnX(actor.spawnX);
    profile.setSpawnY(actor.spawnY);

    profile.setMapId(actor.isAlive() ? actor.mapId : actor.spawnMapId);
    profile.setX(actor.isAlive() ? actor.x : actor.spawnX);
    profile.setY(actor.isAlive() ? actor.y : actor.spawnY);
    profile.setMoveSpeed(actor.moveSpeed);
    profile.setMovementStyle(actor.movementStyle);

    profile.setWidth(actor.width);
    profile.setHeight(actor.height);

    profile.setHitPointsMaximum(actor.hitPointsMaximum);
    profile.setHitPoints(actor.isAlive() ? actor.hitPoints : actor.hitPointsMaximum);
    profile.setBaseDeflections(actor.baseDeflections);
    profile.setBaseResistances(actor.baseResistances);
    profile.setBaseReductions(actor.baseReductions);

    profile.setInventorySlots(inventorySerializer.serialize(actor.inventory));
//    profile.setEquippedItemIds(equipmentSerializer.serialize(actor.equipment));
    profile.setEquippedBagSlots(equipmentSerializer.serialize(actor.equipment));

    profile.setColor(actor.color);
    profile.setSpriteId(actor.spriteId);
    profile.setRenderWidth(actor.renderWidth);
    profile.setRenderHeight(actor.renderHeight);
    profile.setSpriteAnchor(actor.spriteAnchor);

    return profile;
  }

  public Actor hydrate(
      PlayerProfileRecord profile
  ) {
    Inventory inventory = inventorySerializer.hydrate(profile.getInventorySlots(), DEFAULT_INVENTORY_CAPACITY);
    EquipmentLoadout equipmentLoadout = equipmentSerializer.hydrate(profile.getEquippedBagSlots(), inventory);
    return new Actor()
        .withId(profile.getId())
        .withName(profile.getName())
        .withFactions(profile.getFactions())

        .withSpawnMapId(profile.getSpawnMapId())
        .withSpawnX(profile.getSpawnX())
        .withSpawnY(profile.getSpawnY())
        .withRespawnDelayMs(profile.getRespawnDelayMs())

        .withMapId(profile.getMapId())
        .withX(profile.getX())
        .withY(profile.getY())

        .withMoveSpeed(profile.getMoveSpeed())
        .withMovementStyle(profile.getMovementStyle())
        .withController(null)

        .withWidth(profile.getWidth())
        .withHeight(profile.getHeight())

        .withHitPointsMaximum(profile.getHitPointsMaximum())
        .withHitPoints(profile.getHitPoints())
        .withBaseDeflections(profile.getBaseDeflections())
        .withBaseResistances(profile.getBaseResistances())
        .withBaseReductions(profile.getBaseReductions())

        .withColor(profile.getColor())
        .withSpriteId(profile.getSpriteId())
        .withRenderWidth(profile.getRenderWidth())
        .withRenderHeight(profile.getRenderHeight())

        .withInventory(inventory)
        .withEquipment(equipmentLoadout)
        ;
  }
}
