package com.github.srwaggon.mmorpg.assets;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

public class SpriteManifestService {

  private static final String SHEETS_RELATIVE_DIR = "assets/sheets";
  private static final String MANIFEST_RELATIVE_PATH = "assets/sprites.json";
  private static final int DEFAULT_TILE_SIZE = 16;

  private final ObjectMapper objectMapper;
  private final boolean isDev;

  private final AtomicReference<Map<String, Object>> cachedManifest = new AtomicReference<>();

  public SpriteManifestService(ObjectMapper objectMapper, boolean isDev) {
    this.objectMapper = objectMapper;
    this.isDev = isDev;
  }

  public Map<String, Object> getManifest(boolean forceRefresh) {
    if (forceRefresh) {
      cachedManifest.set(null);
    }
    Map<String, Object> existing = cachedManifest.get();
    if (existing != null) {
      return existing;
    }
    Map<String, Object> built = Collections.unmodifiableMap(buildMergedManifest());
    cachedManifest.set(built);
    return built;
  }

  public void invalidateCache() {
    cachedManifest.set(null);
  }

  public Map<String, Object> buildMergedManifest() {
    Map<String, String> sheets = new LinkedHashMap<>();
    Map<String, Object> sprites = new LinkedHashMap<>();

    discoverSheets(sheets, sprites);
    applyManualManifestOverrides(sheets, sprites);

    Map<String, Object> merged = new LinkedHashMap<>();
    merged.put("sheets", sheets);
    merged.put("sprites", sprites);
    return merged;
  }

  private void discoverSheets(Map<String, String> sheets, Map<String, Object> sprites) {
    if (isDev) {
      Path sheetsRoot = Path.of("app/src/main/resources/public", SHEETS_RELATIVE_DIR);
      scanDirectory(sheetsRoot, sheetsRoot, sheets, sprites);
      return;
    }

    try {
      URL resourceUrl = getClass().getResource("/public/" + SHEETS_RELATIVE_DIR);
      if (resourceUrl == null) {
        return;
      }
      URI uri = resourceUrl.toURI();
      if ("jar".equals(uri.getScheme())) {
        try (FileSystem jarFileSystem = FileSystems.newFileSystem(uri, Collections.emptyMap())) {
          Path root = jarFileSystem.getPath("/public/" + SHEETS_RELATIVE_DIR);
          scanDirectory(root, root, sheets, sprites);
        }
      } else {
        Path root = Path.of(uri);
        scanDirectory(root, root, sheets, sprites);
      }
    } catch (IOException | URISyntaxException exception) {
      throw new IllegalStateException("Failed to scan classpath sprite sheets", exception);
    }
  }

  private void scanDirectory(
      Path root,
      Path currentDir,
      Map<String, String> sheets,
      Map<String, Object> sprites
  ) {
    if (!Files.exists(currentDir)) {
      return;
    }

    try (Stream<Path> paths = Files.walk(currentDir)) {
      paths.filter(Files::isRegularFile)
          .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".png"))
          .sorted()
          .forEach(pngPath -> registerDiscoveredPng(root, pngPath, sheets, sprites));
    } catch (IOException exception) {
      throw new IllegalStateException("Failed walking sprite sheet directory: " + currentDir, exception);
    }
  }

  private void registerDiscoveredPng(
      Path root,
      Path pngPath,
      Map<String, String> sheets,
      Map<String, Object> sprites
  ) {
    String fileName = pngPath.getFileName().toString();
    String baseId = fileName.substring(0, fileName.length() - 4);
    String relativeSubpath = root.relativize(pngPath).toString().replace('\\', '/');
    String webAssetPath = SHEETS_RELATIVE_DIR + "/" + relativeSubpath;

    sheets.put(baseId, webAssetPath);

    try (InputStream input = Files.newInputStream(pngPath)) {
      int[] dimensions = readPngDimensions(input);
      if (dimensions != null) {
        sprites.put(baseId, inferSpriteDefinition(baseId, relativeSubpath, dimensions[0], dimensions[1]));
      }
    } catch (IOException exception) {
      throw new IllegalStateException("Failed reading sprite image dimensions: " + pngPath, exception);
    }
  }

  private static int[] readPngDimensions(InputStream input) throws IOException {
    byte[] header = input.readNBytes(24);
    if (header.length < 24 || header[0] != (byte) 0x89 || header[1] != 0x50
        || header[2] != 0x4E || header[3] != 0x47) {
      return null;
    }
    int width = ((header[16] & 0xFF) << 24)
        | ((header[17] & 0xFF) << 16)
        | ((header[18] & 0xFF) << 8)
        | (header[19] & 0xFF);
    int height = ((header[20] & 0xFF) << 24)
        | ((header[21] & 0xFF) << 16)
        | ((header[22] & 0xFF) << 8)
        | (header[23] & 0xFF);
    return new int[]{width, height};
  }


  private Map<String, Object> inferSpriteDefinition(
      String sheetName,
      String relativeSubpath,
      int imageWidth,
      int imageHeight
  ) {
    Map<String, Object> definition = new LinkedHashMap<>();
    definition.put("sheet", sheetName);

    boolean isCharacterSheet = relativeSubpath.startsWith("characters/");
    int fourByFourSize = DEFAULT_TILE_SIZE * 4;

    if (imageWidth == DEFAULT_TILE_SIZE && imageHeight == DEFAULT_TILE_SIZE) {
      definition.put("x", 0);
      definition.put("y", 0);
      definition.put("width", DEFAULT_TILE_SIZE);
      definition.put("height", DEFAULT_TILE_SIZE);
      return definition;
    }

    if (imageWidth == fourByFourSize && imageHeight == fourByFourSize && !isCharacterSheet) {
      definition.put("x", 0);
      definition.put("y", 0);
      definition.put("width", DEFAULT_TILE_SIZE);
      definition.put("height", DEFAULT_TILE_SIZE);
      definition.put("autotile4Bit", true);
      return definition;
    }

    if (imageHeight == fourByFourSize && imageWidth >= DEFAULT_TILE_SIZE * 2 && imageWidth % DEFAULT_TILE_SIZE == 0 && isCharacterSheet) {
      definition.put("width", DEFAULT_TILE_SIZE);
      definition.put("height", DEFAULT_TILE_SIZE);
      definition.put("directionalGrid", Map.of(
          "directions", List.of("DOWN", "UP", "LEFT", "RIGHT"),
          "walkColumns", imageWidth / DEFAULT_TILE_SIZE,
          "frameDurationMs", 140
      ));
      return definition;
    }

    if (imageHeight == DEFAULT_TILE_SIZE && imageWidth > DEFAULT_TILE_SIZE && imageWidth % DEFAULT_TILE_SIZE == 0) {
      definition.put("width", DEFAULT_TILE_SIZE);
      definition.put("height", DEFAULT_TILE_SIZE);
      definition.put("frameDurationMs", 220);
      return definition;
    }

    definition.put("x", 0);
    definition.put("y", 0);
    definition.put("width", imageWidth);
    definition.put("height", imageHeight);
    return definition;
  }

  @SuppressWarnings("unchecked")
  private void applyManualManifestOverrides(Map<String, String> sheets, Map<String, Object> sprites) {
    try (InputStream input = openManualManifestStream()) {
      if (input == null) {
        return;
      }
      Map<String, Object> manualManifest = objectMapper.readValue(input, Map.class);
      Object manualSheets = manualManifest.get("sheets");
      if (manualSheets instanceof Map<?, ?> sheetMap) {
        sheetMap.forEach((key, value) -> {
          if (key != null && value != null) {
            sheets.put(key.toString(), value.toString());
          }
        });
      }
      Object manualSprites = manualManifest.get("sprites");
      if (manualSprites instanceof Map<?, ?> spriteMap) {
        spriteMap.forEach((key, value) -> {
          if (key != null && value != null) {
            sprites.put(key.toString(), value);
          }
        });
      }
    } catch (IOException exception) {
      throw new IllegalStateException("Failed reading manual sprite manifest overrides", exception);
    }
  }

  private InputStream openManualManifestStream() throws IOException {
    if (isDev) {
      Path devManifest = Path.of("app/src/main/resources/public", MANIFEST_RELATIVE_PATH);
      return Files.exists(devManifest) ? Files.newInputStream(devManifest) : null;
    }
    return getClass().getResourceAsStream("/public/" + MANIFEST_RELATIVE_PATH);
  }
}
