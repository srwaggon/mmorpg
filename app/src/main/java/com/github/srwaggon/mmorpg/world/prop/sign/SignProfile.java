package com.github.srwaggon.mmorpg.world.prop.sign;

import java.util.List;

public record SignProfile(
    List<String> lines,
    boolean showSpeechBubble
) {
  public SignProfile {
    lines = lines == null ? List.of() : List.copyOf(lines);
  }
}
