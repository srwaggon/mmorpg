package com.github.srwaggon.mmorpg.social;

public enum ChatScope {
  PROXIMITY,        // Only listeners within rangePixels on the same map (Whisper)
  MAP,              // Everyone on the sender's current map (Say)
  NEIGHBORING_MAPS, // Sender's map + all connected neighbor maps (Yell)
  GLOBAL            // Everyone online (System announcements)
}
