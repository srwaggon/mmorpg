package com.github.srwaggon.mmorpg.item.loot;

import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class LootTable {

  public static final LootTable EMPTY = new LootTable(List.of());

  private final List<LootDropEntry> entries;

  public LootTable(List<LootDropEntry> entries) {
    this.entries = entries != null ? List.copyOf(entries) : List.of();
  }

  public List<LootDropEntry> entries() {
    return Collections.unmodifiableList(entries);
  }

  public List<ItemStack> rollDrops(ItemRegistry itemRegistry, RandomGenerator random) {
    Objects.requireNonNull(itemRegistry, "itemRegistry must not be null");
    Objects.requireNonNull(random, "random must not be null");

    List<ItemStack> droppedStacks = new ArrayList<>();
    for (LootDropEntry entry : entries) {
      if (random.nextDouble() > entry.dropChance()) {
        continue;
      }
      Optional<ItemDefinition> definitionOptional = itemRegistry.findById(entry.itemId());
      if (definitionOptional.isEmpty()) {
        continue;
      }
      ItemDefinition definition = definitionOptional.get();
      int rolledQuantity = entry.minimumQuantity() == entry.maximumQuantity()
          ? entry.minimumQuantity()
          : random.nextInt(entry.minimumQuantity(), entry.maximumQuantity() + 1);
      int clampedQuantity = Math.min(rolledQuantity, definition.getMaximumStackSize());
      if (clampedQuantity >= 1) {
        droppedStacks.add(new ItemStack(definition, clampedQuantity));
      }
    }
    return droppedStacks;
  }
}
