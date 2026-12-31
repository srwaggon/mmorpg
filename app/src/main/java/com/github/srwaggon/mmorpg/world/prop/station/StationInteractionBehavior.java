package com.github.srwaggon.mmorpg.world.prop.station;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropInteractionBehavior;
import com.github.srwaggon.mmorpg.world.prop.interaction.PropSessionService;

public class StationInteractionBehavior implements PropInteractionBehavior {

  private final PropSessionService sessionService;

  public StationInteractionBehavior(
      PropSessionService sessionService
  ) {
    this.sessionService = sessionService;
  }

  @Override
  public boolean supports(Prop prop) {
    return prop.definition().stationProfile() != null;
  }

  @Override
  public boolean interact(GameState gameState, Actor actor, Prop prop, long nowMs) {
    return sessionService.activateStation(actor, prop);
  }
}
