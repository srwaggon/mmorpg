package com.github.srwaggon.mmorpg.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class ClasspathSeedLoader {
  private final ObjectMapper objectMapper;

  public ClasspathSeedLoader(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public <T extends Identifiable<String>> void seedIfEmpty(
      Repository<T, String> repository,
      Class<T> entityType,
      String classpathFolder
  ) {
    if (!repository.findAll().isEmpty()) {
      return;
    }
    for (String resourcePath : listJsonResources(classpathFolder)) {
      T entity = readResource(resourcePath, entityType);
      repository.save(entity);
    }
  }

  public <T extends Identifiable<String>> void seedMissing(
      Repository<T, String> repository,
      Class<T> entityType,
      String classpathFolder
  ) {
    for (String resourcePath : listJsonResources(classpathFolder)) {
      T entity = readResource(resourcePath, entityType);
      if (repository.findById(entity.getId()).isEmpty()) {
        repository.save(entity);
      }
    }
  }

  private List<String> listJsonResources(String classpathFolder) {
    String normalizedFolder = classpathFolder.startsWith("/")
        ? classpathFolder.substring(1)
        : classpathFolder;

    URL folderUrl = Thread.currentThread().getContextClassLoader().getResource(normalizedFolder);
    if (folderUrl == null) {
      return List.of();
    }

    try {
      URI uri = folderUrl.toURI();
      if ("jar".equals(uri.getScheme())) {
        try (FileSystem jarFileSystem = FileSystems.newFileSystem(uri, Collections.emptyMap())) {
          return collectJsonPaths(jarFileSystem.getPath("/" + normalizedFolder), "/" + normalizedFolder);
        }
      }
      return collectJsonPaths(Path.of(uri), "/" + normalizedFolder);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to scan seed folder: " + classpathFolder, exception);
    } catch (URISyntaxException exception) {
      throw new IllegalArgumentException("Invalid seed folder URI: " + classpathFolder, exception);
    }
  }

  private List<String> collectJsonPaths(Path directory, String resourcePrefix) throws IOException {
    try (Stream<Path> paths = Files.list(directory)) {
      return paths
          .filter(path -> path.toString().endsWith(".json"))
          .map(path -> resourcePrefix + "/" + path.getFileName().toString())
          .sorted()
          .toList();
    }
  }

  private <T> T readResource(String resourcePath, Class<T> entityType) {
    try (InputStream stream = ClasspathSeedLoader.class.getResourceAsStream(resourcePath)) {
      if (stream == null) {
        throw new IllegalArgumentException("Missing seed resource: " + resourcePath);
      }
      return objectMapper.readValue(stream, entityType);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to parse seed resource: " + resourcePath, exception);
    }
  }
}
