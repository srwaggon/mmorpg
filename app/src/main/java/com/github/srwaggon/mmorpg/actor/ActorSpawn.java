package com.github.srwaggon.mmorpg.actor;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.annotation.Nullable;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ActorSpawn(
    String spawnId,
    String templateId,
    int tileX,
    int tileY,
    @Nullable String nameOverride
) {
  public ActorSpawn(String spawnId, String templateId, int tileX, int tileY) {
    this(spawnId, templateId, tileX, tileY, null);
  }

  public boolean isAtTile(int candidateTileX, int candidateTileY) {
    return this.tileX == candidateTileX && this.tileY == candidateTileY;
  }
}
