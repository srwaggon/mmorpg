package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.inventory.Inventory;
import com.github.srwaggon.mmorpg.item.stack.ItemStack;
import com.github.srwaggon.mmorpg.net.Packet.ContainerClosedPacket;
import com.github.srwaggon.mmorpg.net.Packet.ContainerStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.InventorySlotStatePacket;
import com.github.srwaggon.mmorpg.net.Packet.StationStatePacket;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.profile.ContainerProfile;
import com.github.srwaggon.mmorpg.world.prop.profile.StationProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PropSessionService {

  private final GameState gameState;

  public PropSessionService(
      GameState gameState
  ) {
    this.gameState = gameState;
  }

  public boolean openContainer(Actor actor, Prop prop) {
    ContainerProfile profile = prop.definition().containerProfile();
    if (profile == null || prop.containerInventory().isEmpty() || !prop.isActive()) {
      return false;
    }

    if (actor.openContainerPropId != null && !actor.openContainerPropId.equals(prop.id())) {
      closeContainer(actor);
    }

    actor.openContainerPropId = prop.id();
    sendContainerSnapshot(actor, prop);
    return true;
  }

  public boolean activateStation(Actor actor, Prop prop) {
    StationProfile profile = prop.definition().stationProfile();
    if (profile == null || !prop.isActive()) {
      return false;
    }

    actor.activeStationPropId = prop.id();
    gameState.emitToActor(actor.id, new StationStatePacket(prop.id(), profile.stationType(), profile.tier(), prop.definition().displayName()));
    return true;
  }

  public void closeContainer(Actor actor) {
    if (actor.openContainerPropId == null) {
      return;
    }
    String closedPropId = actor.openContainerPropId;
    actor.openContainerPropId = null;
    gameState.emitToActor(actor.id, new ContainerClosedPacket(closedPropId));
  }

  public void clearStation(Actor actor) {
    if (actor.activeStationPropId == null) {
      return;
    }
    actor.activeStationPropId = null;
    gameState.emitToActor(actor.id, new StationStatePacket(null, null, 0, null));
  }

  public void closeAllSessions(Actor actor) {
    closeContainer(actor);
    clearStation(actor);
  }

  public void broadcastContainerSnapshotToViewers(GameState gameState, Prop prop) {
    if (prop.containerInventory().isEmpty()) {
      return;
    }
    ContainerStatePacket packet = buildContainerPacket(prop);
    for (Actor viewer : gameState.actorsOnMap(prop.mapId())) {
      if (prop.id().equals(viewer.openContainerPropId)) {
        gameState.emitToActor(viewer.id, packet);
      }
    }
  }

  public void sendContainerSnapshot(Actor actor, Prop prop) {
    if (prop.containerInventory().isEmpty()) {
      return;
    }
    gameState.emitToActor(actor.id, buildContainerPacket(prop));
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
