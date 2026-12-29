package com.github.srwaggon.mmorpg.net.event;

import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.net.OutboundDelivery;
import com.github.srwaggon.mmorpg.net.Packet.ContainerClosedPacket;
import com.github.srwaggon.mmorpg.net.Packet.ContainerStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.InventorySlotStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.StationStatePacket;
import com.github.srwaggon.mmorpg.utility.TypeHandler;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionEvent.ContainerClosed;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionEvent.ContainerUpdated;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionEvent.StationChanged;
import com.github.srwaggon.mmorpg.world.prop.profile.ContainerProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class PropSessionEventTranslators {

  private PropSessionEventTranslators() {}

  public static List<TypeHandler<?, List<OutboundDelivery>>> all() {
    return List.of(
        new ContainerUpdatedTranslator(),
        new ContainerClosedTranslator(),
        new StationChangedTranslator()
    );
  }

  public static class ContainerUpdatedTranslator implements TypeHandler<ContainerUpdated, List<OutboundDelivery>> {
    @Override
    public Class<ContainerUpdated> handledType() {
      return ContainerUpdated.class;
    }

    @Override
    public List<OutboundDelivery> handle(ContainerUpdated event) {
      Prop prop = event.prop();
      if (prop.containerInventory().isEmpty() || prop.definition().containerProfile() == null) {
        return List.of();
      }
      return List.of(OutboundDelivery.ToPlayers.of(event.recipientActorId(), buildContainerPacket(prop)));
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

  public static class ContainerClosedTranslator implements TypeHandler<ContainerClosed, List<OutboundDelivery>> {
    @Override
    public Class<ContainerClosed> handledType() {
      return ContainerClosed.class;
    }

    @Override
    public List<OutboundDelivery> handle(ContainerClosed event) {
      return List.of(OutboundDelivery.ToPlayers.of(
          event.recipientActorId(),
          new ContainerClosedPacket(event.propId())
      ));
    }
  }

  public static class StationChangedTranslator implements TypeHandler<StationChanged, List<OutboundDelivery>> {
    @Override
    public Class<StationChanged> handledType() {
      return StationChanged.class;
    }

    @Override
    public List<OutboundDelivery> handle(StationChanged event) {
      return List.of(OutboundDelivery.ToPlayers.of(
          event.recipientActorId(),
          new StationStatePacket(event.propId(), event.stationType(), event.tier(), event.displayName())
      ));
    }
  }
}
