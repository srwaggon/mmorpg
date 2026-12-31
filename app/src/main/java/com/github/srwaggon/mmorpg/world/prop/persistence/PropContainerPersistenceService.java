package com.github.srwaggon.mmorpg.world.prop.persistence;

import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.inventory.InventorySerializer;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.map.TileMap;
import com.github.srwaggon.mmorpg.world.prop.Prop;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PropContainerPersistenceService {

  private final Repository<ContainerRecord, String> containerRepository;
  private final InventorySerializer inventorySerializer;

  public PropContainerPersistenceService(
      Repository<ContainerRecord, String> containerRepository,
      InventorySerializer inventorySerializer
  ) {
    this.containerRepository = Objects.requireNonNull(containerRepository);
    this.inventorySerializer = Objects.requireNonNull(inventorySerializer);
  }

  public boolean restoreIfSaved(Prop prop) {
    if (prop.isEphemeral()) {
      return false;
    }
    Optional<Inventory> containerOptional = prop.containerInventory();
    if (containerOptional.isEmpty()) {
      return false;
    }

    Optional<ContainerRecord> savedRecord = containerRepository.findById(prop.id());
    if (savedRecord.isEmpty()) {
      return false;
    }

    Inventory target = containerOptional.get();
    Inventory hydrated = inventorySerializer.hydrate(savedRecord.get().slots(), target.capacity());
    List<ItemStack> hydratedSlots = hydrated.slotsSnapshot();
    for (int index = 0; index < target.capacity(); index++) {
      ItemStack stack = hydratedSlots.get(index);
      if (stack == null) {
        target.removeSlot(index);
      } else {
        target.setSlot(index, stack);
      }
    }
    return true;
  }

  public void saveProp(Prop prop) {
    if (prop.isEphemeral()) {
      return;
    }
    prop.containerInventory().ifPresent(inventory -> {
      ContainerRecord record = new ContainerRecord(
          prop.id(),
          inventorySerializer.serialize(inventory)
      );
      containerRepository.save(record);
    });
  }

  public void saveMapContainers(TileMap tileMap) {
    for (Prop prop : tileMap.props()) {
      if (prop.containerInventory().isPresent()) {
        saveProp(prop);
      }
    }
  }

  public void saveAll(GameState gameState) {
    for (TileMap tileMap : gameState.maps()) {
      saveMapContainers(tileMap);
    }
  }

  public void deleteSavedState(String propId) {
    if (propId != null && !propId.isBlank()) {
      containerRepository.findById(propId.trim()).ifPresent(containerRepository::delete);
    }
  }
}
