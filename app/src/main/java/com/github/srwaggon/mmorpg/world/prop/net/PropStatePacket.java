package com.github.srwaggon.mmorpg.world.prop.net;

import com.github.srwaggon.mmorpg.world.SpriteAnchor;
import com.github.srwaggon.mmorpg.world.prop.Prop;
import com.github.srwaggon.mmorpg.world.prop.PropDefinition;
import com.github.srwaggon.mmorpg.world.prop.interaction.InteractionProfile;

import java.util.Optional;

import jakarta.annotation.Nullable;

public record PropStatePacket(
    String id,
    String definitionId,
    String displayName,
    String spriteId,
    int x,
    int y,
    int renderWidth,
    int renderHeight,
    SpriteAnchor spriteAnchor,
    String promptLabel,
    @Nullable CollisionBoxPacket collisionBox
) {
  public record CollisionBoxPacket(int x, int y, int width, int height) {}

  public static PropStatePacket from(Prop prop) {
    PropDefinition definition = prop.definition();
    CollisionBoxPacket collisionBox = prop.walkingCollisionBounds()
        .map(bounds -> new CollisionBoxPacket(
            Math.round(bounds.x()),
            Math.round(bounds.y()),
            Math.round(bounds.width()),
            Math.round(bounds.height())
        ))
        .orElse(null);

    String promptLabel = Optional.ofNullable(prop.definition()
            .interactionProfile())
        .map(InteractionProfile::promptLabel)
        .orElse(null);

    return new PropStatePacket(
        prop.id(),
        definition.id(),
        definition.displayName(),
        prop.activeSpriteId(),
        Math.round(prop.x()),
        Math.round(prop.y()),
        definition.renderWidth(),
        definition.renderHeight(),
        definition.anchor(),
        promptLabel,
        collisionBox
    );
  }
}
