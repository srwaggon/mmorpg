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
import java.util.function.Function;
import java.util.stream.Stream;

public class ClasspathSeedLoader {
  private final ObjectMapper objectMapper;

  public record SeedResource(String resourcePath, String relativeDirectory) {}

  public ClasspathSeedLoader(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public <T> void seedIfEmpty(
      JsonRepository<T, String> repository,
      Class<T> entityType,
      String classpathFolder
  ) {
    if (!repository.findAll().isEmpty()) {
      return;
    }
    for (SeedResource seed : listJsonResources(classpathFolder)) {
      T entity = readResource(seed.resourcePath(), entityType);
      repository.saveInDirectory(entity, seed.relativeDirectory());
    }
  }

  public <T> void seedMissing(
      JsonRepository<T, String> repository,
      Class<T> entityType,
      Function<T, String> idExtractor,
      String classpathFolder
  ) {
    for (SeedResource seed : listJsonResources(classpathFolder)) {
      T entity = readResource(seed.resourcePath(), entityType);
      String id = idExtractor.apply(entity);
      if (repository.findById(id).isEmpty()) {
        repository.saveInDirectory(entity, seed.relativeDirectory());
      }
    }
  }

  private List<SeedResource> listJsonResources(String classpathFolder) {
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
          return collectJsonResources(jarFileSystem.getPath("/" + normalizedFolder), "/" + normalizedFolder);
        }
      }
      return collectJsonResources(Path.of(uri), "/" + normalizedFolder);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to scan seed folder: " + classpathFolder, exception);
    } catch (URISyntaxException exception) {
      throw new IllegalArgumentException("Invalid seed folder URI: " + classpathFolder, exception);
    }
  }

  private List<SeedResource> collectJsonResources(Path rootDirectory, String resourcePrefix) throws IOException {
    try (Stream<Path> paths = Files.walk(rootDirectory)) {
      return paths
          .filter(Files::isRegularFile)
          .filter(path -> path.toString().endsWith(".json"))
          .sorted()
          .map(path -> toSeedResource(rootDirectory, resourcePrefix, path))
          .toList();
    }
  }

  private SeedResource toSeedResource(Path rootDirectory, String resourcePrefix, Path filePath) {
    Path relativeFilePath = rootDirectory.relativize(filePath);
    String normalizedRelativeFile = relativeFilePath.toString().replace('\\', '/');
    Path parent = relativeFilePath.getParent();
    String relativeDirectory = parent == null ? "" : parent.toString().replace('\\', '/');
    return new SeedResource(resourcePrefix + "/" + normalizedRelativeFile, relativeDirectory);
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
