package com.github.srwaggon.mmorpg.world.prop.interaction;

public enum InteractionRangeMode {
  ACTOR_REACH,   // Uses actor.interactionReach() (+ optional extraReachMargin)
  CUSTOM_RANGE,  // Uses explicit minRange / maxRange in pixels
  UNRESTRICTED   // Interactable from anywhere on the map (e.g., click-to-inspect)
}
