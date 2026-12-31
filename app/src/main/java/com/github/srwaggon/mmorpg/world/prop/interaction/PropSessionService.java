package com.github.srwaggon.mmorpg.world.prop.interaction;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.container.ContainerProfile;
import com.github.srwaggon.mmorpg.world.prop.station.StationProfile;

public class PropSessionService {

  private final GameState gameState;

  public PropSessionService(GameState gameState) {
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
    gameState.emit(new PropSessionEvent.StationChanged(
        actor.id,
        prop.id(),
        profile.stationType(),
        profile.tier(),
        prop.definition().displayName()
    ));
    return true;
  }

  public void closeContainer(Actor actor) {
    if (actor.openContainerPropId == null) {
      return;
    }
    String closedPropId = actor.openContainerPropId;
    actor.openContainerPropId = null;
    gameState.emit(new PropSessionEvent.ContainerClosed(actor.id, closedPropId));

    if (actor.mapId != null) {
      gameState.getMap(actor.mapId)
          .flatMap(tileMap -> tileMap.findPropById(closedPropId))
          .ifPresent(prop -> {
            boolean anyOtherViewerOpen = gameState.actorsOnMap(actor.mapId).stream()
                .anyMatch(other -> closedPropId.equals(other.openContainerPropId));
            if (!anyOtherViewerOpen && prop.isAutoRelockEnabled()) {
              prop.lock();
            }
          });
    }
  }


  public void clearStation(Actor actor) {
    if (actor.activeStationPropId == null) {
      return;
    }
    actor.activeStationPropId = null;
    gameState.emit(new PropSessionEvent.StationChanged(actor.id, null, null, 0, null));
  }

  public void closeAllSessions(Actor actor) {
    closeContainer(actor);
    clearStation(actor);
  }

  public void broadcastContainerSnapshotToViewers(GameState state, Prop prop) {
    if (prop.containerInventory().isEmpty()) {
      return;
    }
    for (Actor viewer : state.actorsOnMap(prop.mapId())) {
      if (prop.id().equals(viewer.openContainerPropId)) {
        state.emit(new PropSessionEvent.ContainerUpdated(viewer.id, prop));
      }
    }
  }

  public void sendContainerSnapshot(Actor actor, Prop prop) {
    if (prop.containerInventory().isEmpty()) {
      return;
    }
    gameState.emit(new PropSessionEvent.ContainerUpdated(actor.id, prop));
  }
}
