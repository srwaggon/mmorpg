package com.github.srwaggon.mmorpg.item.net;

import com.github.srwaggon.mmorpg.item.ItemDefinition;

public record ItemSummaryPacket(
    String id,
    String displayName,
    String spriteId
) {
  public static ItemSummaryPacket from(ItemDefinition item) {
    return new ItemSummaryPacket(item.id(), item.displayName(), item.spriteId());
  }
}
