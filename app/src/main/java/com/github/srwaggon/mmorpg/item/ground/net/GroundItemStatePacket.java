package com.github.srwaggon.mmorpg.item.ground.net;

import com.github.srwaggon.mmorpg.item.ground.GroundItem;

public record GroundItemStatePacket(
    String id,
    String itemId,
    String displayName,
    String spriteId,
    int quantity,
    int x,
    int y
) {
  public static GroundItemStatePacket from(GroundItem groundItem) {
    return new GroundItemStatePacket(
        groundItem.id(),
        groundItem.stack().item().id(),
        groundItem.stack().item().displayName(),
        groundItem.stack().item().spriteId(),
        groundItem.stack().quantity(),
        Math.round(groundItem.x()),
        Math.round(groundItem.y())
    );
  }
}
