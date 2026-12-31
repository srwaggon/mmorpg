package com.github.srwaggon.mmorpg.world.map.tile.warp;

import com.github.srwaggon.mmorpg.world.WorldCoordinate;
import com.github.srwaggon.mmorpg.world.map.tile.Tile;

import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.Nullable;

public record WarpData(
    int tileX,
    int tileY,
    String targetMapId,
    @Nullable WorldCoordinate worldCoordinate,
    int targetTileX,
    int targetTileY
) {
  public static List<WarpData> extractWarps(Tile[][] tiles) {
    List<WarpData> extracted = new ArrayList<>();
    for (int row = 0; row < tiles.length; row++) {
      for (int col = 0; col < tiles[row].length; col++) {
        WarpTarget target = tiles[row][col].warpTarget();
        if (target != null) {
          extracted.add(new WarpData(
              col,
              row,
              target.targetMapId(),
              target.worldCoordinate(),
              target.targetTileX(),
              target.targetTileY()
          ));
        }
      }
    }
    return extracted;
  }
}
