package com.github.srwaggon.mmorpg.world.prop.net;

import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.net.OutboundMessage;
import com.github.srwaggon.mmorpg.item.inventory.net.InventorySlotStatePacket;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionEvent;
import com.github.srwaggon.mmorpg.world.prop.profile.ContainerProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ContainerUpdatedTranslator implements TypeHandler<PropSessionEvent.ContainerUpdated, List<OutboundMessage>> {
  @Override
  public Class<PropSessionEvent.ContainerUpdated> handledType() {
    return PropSessionEvent.ContainerUpdated.class;
  }

  @Override
  public List<OutboundMessage> handle(PropSessionEvent.ContainerUpdated event) {
    Prop prop = event.prop();
    if (prop.containerInventory().isEmpty() || prop.definition().containerProfile() == null) {
      return List.of();
    }
    return List.of(OutboundMessage.toPlayer(event.recipientActorId(), buildContainerPacket(prop)));
  }

  private ContainerStatePacket buildContainerPacket(Prop prop) {
    ContainerProfile profile = Objects.requireNonNull(prop.definition().containerProfile());
    Inventory inventory = prop.containerInventory().orElseThrow();
    List<InventorySlotStatePacket> slotPackets = new ArrayList<>();
    List<ItemStack> rawSlots = inventory.slotsSnapshot();
    for (int index = 0; index < rawSlots.size(); index++) {
      ItemStack stack = rawSlots.get(index);
      if (stack != null) {
        slotPackets.add(InventorySlotStatePacket.from(index, stack, false));
      }
    }
    return new ContainerStatePacket(
        prop.id(),
        prop.definition().displayName(),
        profile.allowDeposits(),
        inventory.capacity(),
        slotPackets
    );
  }
}
