package com.github.srwaggon.mmorpg.world.map.tile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class TilePalette {

  private static final String EXTRA_SYMBOLS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@$%&*+=-";

  private final Map<String, TileTemplate> templatesById;
  private final Map<Character, Tile> globalTilesBySymbol;

  public TilePalette(Collection<TileTemplate> globalTemplates) {
    this.templatesById = new HashMap<>();
    this.globalTilesBySymbol = new HashMap<>();

    for (TileTemplate template : globalTemplates) {
      templatesById.put(template.getId(), template);
      if (template.getSymbol() != '\0') {
        globalTilesBySymbol.put(template.getSymbol(), template.toTile());
      }
    }
  }

  public Tile resolveSymbol(char symbol, Map<Character, String> localOverrides) {
    if (localOverrides != null && localOverrides.containsKey(symbol)) {
      String templateId = localOverrides.get(symbol);
      TileTemplate template = templatesById.get(templateId);
      if (template == null) {
        throw new IllegalStateException("Unknown tile template '" + templateId + "' in map palette.");
      }
      return template.toTile();
    }

    Tile globalTile = globalTilesBySymbol.get(symbol);
    if (globalTile != null) {
      return globalTile;
    }

    return Tile.DEFAULT_TILE;
  }

  public EncodedGrid encodeGrid(Tile[][] tiles) {
    Map<String, Character> symbolBySpriteId = new HashMap<>();
    Map<Character, String> localPalette = new LinkedHashMap<>();

    for (var entry : globalTilesBySymbol.entrySet()) {
      symbolBySpriteId.put(entry.getValue().spriteId(), entry.getKey());
    }

    List<String> rows = new ArrayList<>(tiles.length);
    for (Tile[] tileRow : tiles) {
      StringBuilder line = new StringBuilder(tileRow.length);
      for (Tile tile : tileRow) {
        char symbol = symbolBySpriteId.computeIfAbsent(tile.spriteId(), spriteId -> {
          char assigned = allocateUnusedSymbol(symbolBySpriteId.values());
          findTemplateIdBySprite(spriteId).ifPresent(templateId -> localPalette.put(assigned, templateId));
          return assigned;
        });
        line.append(symbol);
      }
      rows.add(line.toString());
    }

    return new EncodedGrid(rows, localPalette);
  }

  public Optional<TileTemplate> findTemplate(String templateId) {
    return Optional.ofNullable(templatesById.get(templateId));
  }

  public List<TileTemplate> allTemplates() {
    return List.copyOf(templatesById.values());
  }

  private Optional<String> findTemplateIdBySprite(String spriteId) {
    return templatesById.values().stream()
        .filter(template -> Objects.equals(template.getSpriteId(), spriteId))
        .map(TileTemplate::getId)
        .findFirst();
  }

  private char allocateUnusedSymbol(Collection<Character> usedSymbols) {
    for (int index = 0; index < EXTRA_SYMBOLS.length(); index++) {
      char candidate = EXTRA_SYMBOLS.charAt(index);
      if (!usedSymbols.contains(candidate)) {
        return candidate;
      }
    }
    throw new IllegalStateException("Exhausted available ASCII palette symbols for map.");
  }

  public record EncodedGrid(List<String> rows, Map<Character, String> localPalette) {}
}
