package com.github.srwaggon.mmorpg.world.prop.lifecycle;

import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.persistence.PropContainerPersistenceService;
import com.github.srwaggon.mmorpg.world.prop.profile.ContainerProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.HarvestYield;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class PropContainerInitializer {

  private final ItemRegistry itemRegistry;
  private final PropContainerPersistenceService persistenceService;

  public PropContainerInitializer(
      ItemRegistry itemRegistry,
      PropContainerPersistenceService persistenceService
  ) {
    this.itemRegistry = Objects.requireNonNull(itemRegistry);
    this.persistenceService = Objects.requireNonNull(persistenceService);
  }

  public void populateInitialItems(Prop prop) {
    ContainerProfile profile = prop.definition().containerProfile();
    if (profile == null || prop.containerInventory().isEmpty()) {
      return;
    }

    if (persistenceService.restoreIfSaved(prop)) {
      return;
    }

    var inventory = prop.containerInventory().get();
    ThreadLocalRandom random = ThreadLocalRandom.current();

    for (HarvestYield entry : profile.initialItems()) {
      if (random.nextFloat() > entry.dropChance()) {
        continue;
      }
      itemRegistry.findById(entry.itemId()).ifPresent(item -> {
        int quantity = entry.minQuantity() == entry.maxQuantity()
            ? entry.minQuantity()
            : random.nextInt(entry.minQuantity(), entry.maxQuantity() + 1);
        inventory.addItem(item, quantity);
      });
    }

    persistenceService.saveProp(prop);
  }
}
