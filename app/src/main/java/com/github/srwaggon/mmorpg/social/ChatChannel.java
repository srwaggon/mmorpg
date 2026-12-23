package com.github.srwaggon.mmorpg.social;

import com.github.srwaggon.mmorpg.persistence.Identifiable;

public class ChatChannel implements Identifiable<String> {
  private String id;                 // e.g., "SAY", "YELL", "WHISPER", "SYSTEM"
  private String commandPrefix;      // e.g., "", "/y ", "/w "
  private String colorHex;           // e.g., "#f8fafc", "#f87171", "#c084fc", "#facc15"
  private ChatScope scope;           // MAP, NEIGHBORING_MAPS, PROXIMITY, GLOBAL
  private float rangePixels;         // Used when scope == PROXIMITY (e.g., 160f = 5 tiles)
  private boolean showSpeechBubble;  // Prepares cleanly for overhead chat bubbles!

  public ChatChannel() {}

  @Override public String getId() { return id; }
  @Override public void setId(String id) { this.id = id; }

  public String getCommandPrefix() { return commandPrefix; }
  public void setCommandPrefix(String commandPrefix) { this.commandPrefix = commandPrefix; }

  public String getColorHex() { return colorHex; }
  public void setColorHex(String colorHex) { this.colorHex = colorHex; }

  public ChatScope getScope() { return scope; }
  public void setScope(ChatScope scope) { this.scope = scope; }

  public float getRangePixels() { return rangePixels; }
  public void setRangePixels(float rangePixels) { this.rangePixels = rangePixels; }

  public boolean isShowSpeechBubble() { return showSpeechBubble; }
  public void setShowSpeechBubble(boolean showSpeechBubble) { this.showSpeechBubble = showSpeechBubble; }
}
